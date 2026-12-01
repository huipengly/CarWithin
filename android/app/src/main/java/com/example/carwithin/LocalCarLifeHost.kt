package com.example.carwithin

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

internal enum class LocalCarLifeHost(val title: String) {
    OPPO("OPPO Car+"),
    BAIDU_CARLIFE("百度 CarLife+"),
    UNKNOWN("系统车联");

    val delaysLaunchForWarmReconnect: Boolean
        get() = this == BAIDU_CARLIFE

    val bringsSelfToFrontOnVideoInit: Boolean
        get() = this == BAIDU_CARLIFE

    fun launch(activity: Activity?, appContext: Context, onLog: (String) -> Unit) {
        val launcher = activity ?: appContext
        val startComponent: (String, String) -> Boolean = { pkg, cls ->
            val intent = Intent().setComponent(ComponentName(pkg, cls)).apply {
                if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { launcher.startActivity(intent) }.isSuccess
        }
        val startPackage: (String) -> Boolean = { pkg ->
            val intent = launcher.packageManager.getLaunchIntentForPackage(pkg)?.apply {
                if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            intent != null && runCatching { launcher.startActivity(intent) }.isSuccess
        }
        launchWith(startComponent, startPackage, onLog)
    }

    internal fun launchWith(
        startComponent: (packageName: String, activityName: String) -> Boolean,
        startPackage: (packageName: String) -> Boolean,
        onLog: (String) -> Unit,
    ) {
        when (this) {
            OPPO -> {
                if (startComponent(OPPO_CAR_PLUS_PACKAGE, OPPO_CARLIFE_ACTIVITY)) return
                if (startPackage(OPPO_CAR_PLUS_PACKAGE)) {
                    onLog("已打开 OPPO Car+，请进入 CarLife 连接界面")
                } else {
                    onLog("无法直接打开 OPPO Car+，请从系统车联界面手动进入 CarLife")
                }
            }
            BAIDU_CARLIFE -> {
                if (startComponent(BAIDU_CARLIFE_PACKAGE, BAIDU_CARLIFE_ACTIVITY)) {
                    onLog("已打开百度 CarLife+，等待本机端口连接")
                    return
                }
                if (startPackage(BAIDU_CARLIFE_PACKAGE)) {
                    onLog("已打开百度 CarLife+，等待本机端口连接")
                } else {
                    onLog("无法直接打开百度 CarLife+，请手动打开后返回 CarWithin")
                }
            }
            UNKNOWN -> {
                onLog("未检测到已适配的本机 CarLife 组件，请安装「百度 CarLife+」或从系统车联界面手动进入 CarLife")
            }
        }
    }

    companion object {
        const val OPPO_CAR_PLUS_PACKAGE = "com.oplus.ocar"
        const val OPPO_CARLIFE_ACTIVITY = "$OPPO_CAR_PLUS_PACKAGE.CarlifeActivity"

        const val BAIDU_CARLIFE_PACKAGE = "com.baidu.carlife"
        const val BAIDU_CARLIFE_ACTIVITY = "$BAIDU_CARLIFE_PACKAGE.CarlifeActivity"

        fun detect(context: Context): LocalCarLifeHost = detect { pkg ->
            isPackageInstalled(context.packageManager, pkg)
        }

        internal fun detect(isInstalled: (String) -> Boolean): LocalCarLifeHost = when {
            isInstalled(OPPO_CAR_PLUS_PACKAGE) -> OPPO
            isInstalled(BAIDU_CARLIFE_PACKAGE) -> BAIDU_CARLIFE
            else -> UNKNOWN
        }

        private fun isPackageInstalled(packageManager: PackageManager, packageName: String): Boolean =
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageInfo(packageName, 0)
                }
            }.isSuccess
    }
}
