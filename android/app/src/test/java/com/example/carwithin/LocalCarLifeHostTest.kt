package com.example.carwithin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalCarLifeHostTest {
    @Test
    fun detectsOppoCarPlusWhenInstalled() {
        val host = LocalCarLifeHost.detect { it == LocalCarLifeHost.OPPO_CAR_PLUS_PACKAGE }
        assertEquals(LocalCarLifeHost.OPPO, host)
        assertEquals("OPPO Car+", host.title)
        assertFalse(host.delaysLaunchForWarmReconnect)
        assertFalse(host.bringsSelfToFrontOnVideoInit)
    }

    @Test
    fun prefersOppoCarPlusOverStandaloneBaiduCarLife() {
        val installed = setOf(
            LocalCarLifeHost.OPPO_CAR_PLUS_PACKAGE,
            LocalCarLifeHost.BAIDU_CARLIFE_PACKAGE,
        )
        val host = LocalCarLifeHost.detect { it in installed }
        assertEquals(LocalCarLifeHost.OPPO, host)
    }

    @Test
    fun detectsStandaloneBaiduCarLifeWhenInstalled() {
        val host = LocalCarLifeHost.detect { it == LocalCarLifeHost.BAIDU_CARLIFE_PACKAGE }
        assertEquals(LocalCarLifeHost.BAIDU_CARLIFE, host)
        assertEquals("百度 CarLife+", host.title)
        assertTrue(host.delaysLaunchForWarmReconnect)
        assertTrue(host.bringsSelfToFrontOnVideoInit)
    }

    @Test
    fun fallsBackToUnknownWhenNoHostInstalled() {
        val host = LocalCarLifeHost.detect { false }
        assertEquals(LocalCarLifeHost.UNKNOWN, host)
        assertFalse(host.delaysLaunchForWarmReconnect)
        assertFalse(host.bringsSelfToFrontOnVideoInit)
    }

    @Test
    fun oppoLaunchTriesDirectCarlifeActivityFirst() {
        val components = mutableListOf<Pair<String, String>>()
        val packages = mutableListOf<String>()
        val logs = mutableListOf<String>()

        LocalCarLifeHost.OPPO.launchWith(
            startComponent = { pkg, cls ->
                components += pkg to cls
                true
            },
            startPackage = { pkg ->
                packages += pkg
                true
            },
            onLog = { logs += it },
        )

        assertEquals(
            listOf(LocalCarLifeHost.OPPO_CAR_PLUS_PACKAGE to LocalCarLifeHost.OPPO_CARLIFE_ACTIVITY),
            components,
        )
        assertTrue(packages.isEmpty())
        assertTrue(logs.isEmpty())
    }

    @Test
    fun oppoLaunchFallsBackToPackageLaunchWhenDirectFails() {
        val packages = mutableListOf<String>()
        val logs = mutableListOf<String>()

        LocalCarLifeHost.OPPO.launchWith(
            startComponent = { _, _ -> false },
            startPackage = { pkg ->
                packages += pkg
                true
            },
            onLog = { logs += it },
        )

        assertEquals(listOf(LocalCarLifeHost.OPPO_CAR_PLUS_PACKAGE), packages)
        assertEquals(listOf("已打开 OPPO Car+，请进入 CarLife 连接界面"), logs)
    }

    @Test
    fun oppoLaunchLogsFallbackGuidanceWhenBothFail() {
        val logs = mutableListOf<String>()

        LocalCarLifeHost.OPPO.launchWith(
            startComponent = { _, _ -> false },
            startPackage = { false },
            onLog = { logs += it },
        )

        assertEquals(listOf("无法直接打开 OPPO Car+，请从系统车联界面手动进入 CarLife"), logs)
    }

    @Test
    fun baiduCarLifeLaunchTriesDirectActivityFirst() {
        val components = mutableListOf<Pair<String, String>>()
        val packages = mutableListOf<String>()
        val logs = mutableListOf<String>()

        LocalCarLifeHost.BAIDU_CARLIFE.launchWith(
            startComponent = { pkg, cls ->
                components += pkg to cls
                true
            },
            startPackage = { pkg ->
                packages += pkg
                true
            },
            onLog = { logs += it },
        )

        assertEquals(
            listOf(LocalCarLifeHost.BAIDU_CARLIFE_PACKAGE to LocalCarLifeHost.BAIDU_CARLIFE_ACTIVITY),
            components,
        )
        assertTrue(packages.isEmpty())
        assertEquals(listOf("已打开百度 CarLife+，等待本机端口连接"), logs)
    }

    @Test
    fun baiduCarLifeLaunchFallsBackToPackageAndLogsOnFailure() {
        val packages = mutableListOf<String>()
        val logs = mutableListOf<String>()

        LocalCarLifeHost.BAIDU_CARLIFE.launchWith(
            startComponent = { _, _ -> false },
            startPackage = { pkg ->
                packages += pkg
                false
            },
            onLog = { logs += it },
        )

        assertEquals(listOf(LocalCarLifeHost.BAIDU_CARLIFE_PACKAGE), packages)
        assertEquals(listOf("无法直接打开百度 CarLife+，请手动打开后返回 CarWithin"), logs)
    }

    @Test
    fun unknownHostLogsGuidanceWithoutLaunchingAnything() {
        var launched = false
        val logs = mutableListOf<String>()

        LocalCarLifeHost.UNKNOWN.launchWith(
            startComponent = { _, _ ->
                launched = true
                true
            },
            startPackage = {
                launched = true
                true
            },
            onLog = { logs += it },
        )

        assertFalse(launched)
        assertEquals(1, logs.size)
        assertTrue(logs.single().contains("百度 CarLife+"))
    }
}
