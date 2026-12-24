package com.example.data.remote

import com.example.data.model.DeviceProfileDetails
import com.example.data.model.OpenWrtDevice
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object OpenWrtNetwork {
    const val DEFAULT_ASU_URL = "https://sysupgrade.openwrt.org"
    const val DEFAULT_DOWNLOADS_URL = "https://downloads.openwrt.org"
    const val ARCHIVE_DOWNLOADS_URL = "https://archive.openwrt.org"
    const val LEGACY_19_VERSION = "19.07.10"

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "WrtForge-Android/1.0")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .addInterceptor(logging)
            .build()
    }

    val apiService: OpenWrtApiService by lazy {
        Retrofit.Builder()
            .baseUrl("$DEFAULT_ASU_URL/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenWrtApiService::class.java)
    }

    fun isLegacyVersion(version: String): Boolean =
        version.startsWith("19.07") || version.startsWith("18.06") || version.startsWith("17.01")

    fun parseVersions(rawJson: String): List<String> {
        val found = linkedSetOf<String>()
        runCatching {
            val root = JSONObject(rawJson)
            // Support "latest" and "versions" string arrays
            listOf("latest", "versions").forEach { key ->
                root.optJSONArray(key)?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i).trim()
                        if (v.isNotEmpty()) found.add(v)
                    }
                }
            }
            // overview.json format: { "branches": { "24.10": { "versions": [...] } } }
            root.optJSONObject("branches")?.let { branches ->
                val keys = branches.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val branch = branches.optJSONObject(key) ?: continue
                    val versions = branch.optJSONArray("versions") ?: continue
                    for (i in 0 until versions.length()) {
                        val v = versions.optString(i).trim()
                        if (v.isNotEmpty()) found.add(v)
                    }
                }
            }
        }
        // Always include OpenWrt 19.07.10 archive option for legacy 4/32 routers like TL-WR740N
        found.add(LEGACY_19_VERSION)

        // Sort newest stable releases first, keeping 19.07.10 and SNAPSHOT accessible
        return found.toList().sortedWith { a, b ->
            when {
                a.equals("SNAPSHOT", ignoreCase = true) && !b.equals("SNAPSHOT", ignoreCase = true) -> 1
                b.equals("SNAPSHOT", ignoreCase = true) && !a.equals("SNAPSHOT", ignoreCase = true) -> -1
                else -> compareVersionStrings(b, a)
            }
        }
    }

    private fun compareVersionStrings(a: String, b: String): Int {
        val pa = a.split(".", "-").map { it.toIntOrNull() }
        val pb = b.split(".", "-").map { it.toIntOrNull() }
        val len = maxOf(pa.size, pb.size)
        for (i in 0 until len) {
            val na = pa.getOrNull(i)
            val nb = pb.getOrNull(i)
            if (na != null && nb != null && na != nb) return na.compareTo(nb)
        }
        return a.compareTo(b)
    }

    fun effectiveDownloadsBase(downloadsBase: String, version: String): String {
        return if (isLegacyVersion(version)) ARCHIVE_DOWNLOADS_URL else downloadsBase.trimEnd('/')
    }

    fun overviewUrl(downloadsBase: String, version: String): String {
        val base = effectiveDownloadsBase(downloadsBase, version)
        return if (version.equals("SNAPSHOT", ignoreCase = true)) {
            "$base/snapshots/.overview.json"
        } else {
            "$base/releases/$version/.overview.json"
        }
    }

    fun profilesUrl(downloadsBase: String, version: String, target: String, subtarget: String): String {
        val base = effectiveDownloadsBase(downloadsBase, version)
        return if (version.equals("SNAPSHOT", ignoreCase = true)) {
            "$base/snapshots/targets/$target/$subtarget/profiles.json"
        } else {
            "$base/releases/$version/targets/$target/$subtarget/profiles.json"
        }
    }

    fun targetImageUrl(version: String, target: String, subtarget: String, imageName: String, downloadsBase: String): String {
        val base = effectiveDownloadsBase(downloadsBase, version)
        return if (version.equals("SNAPSHOT", ignoreCase = true)) {
            "$base/snapshots/targets/$target/$subtarget/$imageName"
        } else {
            "$base/releases/$version/targets/$target/$subtarget/$imageName"
        }
    }

    fun imageBuilderTarUrl(version: String, target: String, subtarget: String, downloadsBase: String): String {
        val base = effectiveDownloadsBase(downloadsBase, version)
        val file = "openwrt-imagebuilder-$version-$target-$subtarget.Linux-x86_64.tar.xz"
        return "$base/releases/$version/targets/$target/$subtarget/$file"
    }

    fun parseOverviewDevices(rawJson: String, version: String): List<OpenWrtDevice> {
        val devices = mutableListOf<OpenWrtDevice>()
        val root = JSONObject(rawJson)

        val profilesArray = root.optJSONArray("profiles")
        if (profilesArray != null) {
            for (i in 0 until profilesArray.length()) {
                val obj = profilesArray.optJSONObject(i) ?: continue
                val profileId = obj.optString("id").trim()
                parseDeviceObject(profileId, obj, version)?.let { devices.add(it) }
            }
            return devices.sortedBy { it.title.lowercase() }
        }

        val profilesObject = root.optJSONObject("profiles") ?: return emptyList()
        val keys = profilesObject.keys()
        while (keys.hasNext()) {
            val profileId = keys.next().trim()
            val obj = profilesObject.optJSONObject(profileId) ?: continue
            parseDeviceObject(profileId, obj, version)?.let { devices.add(it) }
        }
        return devices.sortedBy { it.title.lowercase() }
    }

    private fun parseDeviceObject(
        profileId: String,
        obj: JSONObject,
        version: String,
    ): OpenWrtDevice? {
        val fullTarget = obj.optString("target").trim()
        if (profileId.isEmpty() || !fullTarget.contains("/")) return null
        val targetParts = fullTarget.split("/", limit = 2)
        val target = targetParts[0]
        val subtarget = targetParts[1]
        val titlesArray = obj.optJSONArray("titles")
        val (vendor, model, title) = parseTitle(titlesArray, profileId)
        return OpenWrtDevice(
            profileId = profileId,
            title = title,
            vendor = vendor,
            model = model,
            target = target,
            subtarget = subtarget,
            version = version,
        )
    }

    private fun parseTitle(titlesArray: JSONArray?, fallbackId: String): Triple<String, String, String> {
        if (titlesArray == null || titlesArray.length() == 0) {
            val pretty = fallbackId.replace("_", " ").replace("-", " ")
                .split(" ")
                .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
            return Triple("Generic", pretty, pretty)
        }
        val first = titlesArray.optJSONObject(0)
        if (first != null) {
            val vendor = first.optString("vendor").trim()
            val model = first.optString("model").trim()
            val variant = first.optString("variant").trim()
            val rawTitle = first.optString("title").trim()
            val full = when {
                rawTitle.isNotEmpty() -> rawTitle
                else -> listOf(vendor, model, variant).filter { it.isNotEmpty() }.joinToString(" ")
            }
            val safeVendor = vendor.ifEmpty { full.substringBefore(" ", "OpenWrt") }
            val safeModel = model.ifEmpty { full }
            return Triple(safeVendor, safeModel, full.ifEmpty { fallbackId })
        }
        return Triple("OpenWrt", fallbackId, fallbackId)
    }

    fun parseProfileDetails(rawJson: String, profileId: String): DeviceProfileDetails {
        val root = JSONObject(rawJson)
        val arch = root.optString("arch_packages")
        val versionNumber = root.optString("version_number").ifBlank { null }
        val versionCode = root.optString("version_code").ifBlank { null }
        val imagePrefix = root.optString("image_prefix").ifBlank { null }
        val sourceDateEpoch = if (root.has("source_date_epoch")) root.optLong("source_date_epoch") else null

        val commonPackages = mutableListOf<String>()
        root.optJSONArray("default_packages")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optString(i).trim()
                if (p.isNotEmpty()) commonPackages.add(p)
            }
        }

        val profileObj = root.optJSONObject("profiles")?.optJSONObject(profileId)
        val devicePackages = mutableListOf<String>()
        profileObj?.optJSONArray("device_packages")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optString(i).trim()
                if (p.isNotEmpty()) devicePackages.add(p)
            }
        }

        val filesystems = linkedSetOf<String>()
        val archiveImages = mutableListOf<com.example.data.model.BuildImage>()
        profileObj?.optJSONArray("images")?.let { imgs ->
            for (i in 0 until imgs.length()) {
                val imgObj = imgs.optJSONObject(i) ?: continue
                val name = imgObj.optString("name").trim()
                val type = imgObj.optString("type").trim()
                val fs = imgObj.optString("filesystem").trim()
                val sha = imgObj.optString("sha256").trim()
                if (fs.isNotEmpty()) filesystems.add(fs)
                if (name.isNotEmpty()) {
                    archiveImages.add(
                        com.example.data.model.BuildImage(
                            name = name,
                            type = type,
                            filesystem = fs,
                            sha256 = sha,
                        )
                    )
                }
            }
        }

        val titles = mutableListOf<String>()
        profileObj?.optJSONArray("titles")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val t = obj.optString("title").trim().ifEmpty {
                    listOf(obj.optString("vendor"), obj.optString("model"), obj.optString("variant"))
                        .map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
                }
                if (t.isNotEmpty()) titles.add(t)
            }
        }

        val mergedDefaults = (commonPackages + devicePackages).distinct()
        return DeviceProfileDetails(
            profileId = profileId,
            archPackages = arch,
            defaultPackages = mergedDefaults,
            supportedFilesystems = filesystems.toList(),
            titles = titles,
            sourceDateEpoch = sourceDateEpoch,
            versionNumber = versionNumber,
            versionCode = versionCode,
            imagePrefix = imagePrefix,
            archiveImages = archiveImages,
        )
    }
}
