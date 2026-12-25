package app.lawnchair.upchord

import android.app.SearchManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.graphics.drawable.toBitmap
import java.util.Locale

enum class UpchordAppCategory {
    ALL,
    MEDIA,
    SOCIAL,
    TOOLS,
    GAMES,
}

data class UpchordAppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val category: UpchordAppCategory,
    val icon: Bitmap?,
    val installTimeMs: Long,
)

object UpchordAppRepository {

    fun loadInstalledApps(context: Context): List<UpchordAppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
        return resolved
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                val iconBitmap = runCatching {
                    info.loadIcon(pm).toBitmap(width = 96, height = 96)
                }.getOrNull()
                val appInfo = info.activityInfo.applicationInfo
                val installTime = runCatching {
                    pm.getPackageInfo(pkg, 0).firstInstallTime
                }.getOrDefault(0L)
                UpchordAppEntry(
                    label = label,
                    packageName = pkg,
                    activityName = info.activityInfo.name,
                    category = resolveCategory(pkg, appInfo),
                    icon = iconBitmap,
                    installTimeMs = installTime,
                )
            }
            .distinctBy { "${it.packageName}/${it.activityName}" }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
            .toList()
    }

    private fun resolveCategory(packageName: String, appInfo: ApplicationInfo?): UpchordAppCategory {
        val lowerPkg = packageName.lowercase(Locale.ROOT)
        if (lowerPkg.contains("upchord") ||
            lowerPkg.contains("music") ||
            lowerPkg.contains("spotify") ||
            lowerPkg.contains("youtube") ||
            lowerPkg.contains("sound") ||
            lowerPkg.contains("media") ||
            lowerPkg.contains("player")
        ) {
            return UpchordAppCategory.MEDIA
        }
        if (lowerPkg.contains("whatsapp") ||
            lowerPkg.contains("telegram") ||
            lowerPkg.contains("instagram") ||
            lowerPkg.contains("discord") ||
            lowerPkg.contains("reddit") ||
            lowerPkg.contains("twitter") ||
            lowerPkg.contains("messenger")
        ) {
            return UpchordAppCategory.SOCIAL
        }

        return when (appInfo?.category) {
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            -> UpchordAppCategory.MEDIA

            ApplicationInfo.CATEGORY_SOCIAL,
            ApplicationInfo.CATEGORY_NEWS,
            -> UpchordAppCategory.SOCIAL

            ApplicationInfo.CATEGORY_GAME -> UpchordAppCategory.GAMES

            else -> UpchordAppCategory.TOOLS
        }
    }

    fun launchApp(context: Context, app: UpchordAppEntry) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName) ?: return
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(fallback) }
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun launchUpchordSearch(context: Context, upchordPkg: String, query: String) {
        val searchIntent = Intent(MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH).apply {
            setPackage(upchordPkg)
            putExtra(SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(searchIntent) }.onFailure {
            val fallback = context.packageManager.getLaunchIntentForPackage(upchordPkg) ?: return
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(fallback) }
        }
    }

    fun launchWebSearch(context: Context, query: String) {
        val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webSearch) }.onFailure {
            val browser = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(browser) }
        }
    }

    fun openSystemAction(context: Context, action: String) {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
