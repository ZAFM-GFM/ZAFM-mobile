package com.example

import com.example.data.AppUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppUpdaterTest {

    @Test
    fun `parseSemVer normalizes tags and compares versions accurately`() {
        val v10 = AppUpdater.parseSemVer("1.0")
        val v100 = AppUpdater.parseSemVer("v1.0.0")
        val v101 = AppUpdater.parseSemVer("worship-v1.0.1")
        val v1100 = AppUpdater.parseSemVer("v1.10.0")
        val v190 = AppUpdater.parseSemVer("v1.9.0")
        val v200Beta = AppUpdater.parseSemVer("v2.0.0-beta.1")
        val v200 = AppUpdater.parseSemVer("v2.0.0")

        assertNotNull(v10)
        assertEquals(0, v10!!.compareTo(v100!!))
        assertTrue(v101!! > v100)
        assertTrue(v1100!! > v190!!)
        assertTrue(v200!! > v200Beta!!)
        assertTrue(v200Beta > v1100)
        assertNull(AppUpdater.parseSemVer("not-a-version"))
    }

    @Test
    fun `repo slug validation accepts owner slash repo and rejects placeholders`() {
        assertTrue(AppUpdater.isValidRepoSlug("praise-dev/ZAFM-mobile"))
        assertFalse(AppUpdater.isValidRepoSlug(""))
        assertFalse(AppUpdater.isValidRepoSlug("YOUR_GITHUB_OWNER/ZAFM-mobile"))
        assertFalse(AppUpdater.isValidRepoSlug("only-one-part"))
        assertFalse(AppUpdater.isValidRepoSlug("owner/repo/extra"))
    }

    @Test
    fun `download url allowlist accepts github https only`() {
        assertTrue(AppUpdater.isAllowedDownloadUrl("https://github.com/org/repo/releases/download/v1.0.1/app.apk"))
        assertTrue(AppUpdater.isAllowedDownloadUrl("https://objects.githubusercontent.com/abc/def.apk"))
        assertTrue(AppUpdater.isAllowedDownloadUrl("https://release-assets.githubusercontent.com/abc/def.apk"))
        assertFalse(AppUpdater.isAllowedDownloadUrl("http://github.com/org/repo/app.apk"))
        assertFalse(AppUpdater.isAllowedDownloadUrl("https://evil.example.com/app.apk"))
    }

    @Test
    fun `extractExpectedSha256 finds matching apk checksum`() {
        val hash = "a".repeat(64)
        val content = """
            ${"b".repeat(64)}  ZAFM-Admin-v1.0.1-debug.apk
            $hash  ZAFM-Worship-v1.0.1-release.apk
        """.trimIndent()
        assertEquals(hash, AppUpdater.extractExpectedSha256(content, "ZAFM-Worship-v1.0.1-release.apk"))
        assertNull(AppUpdater.extractExpectedSha256(content, "ZAFM-Worship-v9.9.9-release.apk"))
    }

    @Test
    fun `findBestReleaseUpdate prefers dedicated newer release and signed apk`() {
        val json = """
            [
              {
                "tag_name": "v1.0.2",
                "name": "ZAFM Worship & Admin v1.0.2",
                "body": "Combined release",
                "draft": false,
                "prerelease": false,
                "html_url": "https://github.com/org/ZAFM-mobile/releases/tag/v1.0.2",
                "assets": [
                  {
                    "name": "ZAFM-Worship-v1.0.2-debug.apk",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/v1.0.2/ZAFM-Worship-v1.0.2-debug.apk",
                    "size": 12000000
                  },
                  {
                    "name": "ZAFM-Worship-v1.0.2-release.apk",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/v1.0.2/ZAFM-Worship-v1.0.2-release.apk",
                    "size": 9500000
                  },
                  {
                    "name": "ZAFM-Admin-v1.0.2-release.apk",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/v1.0.2/ZAFM-Admin-v1.0.2-release.apk",
                    "size": 8000000
                  },
                  {
                    "name": "SHA256SUMS.txt",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/v1.0.2/SHA256SUMS.txt",
                    "size": 256
                  }
                ]
              },
              {
                "tag_name": "worship-v1.0.2",
                "name": "ZAFM Worship v1.0.2",
                "body": "Client notes",
                "draft": false,
                "prerelease": false,
                "html_url": "https://github.com/org/ZAFM-mobile/releases/tag/worship-v1.0.2",
                "assets": [
                  {
                    "name": "ZAFM-Worship-v1.0.2-release.apk",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/worship-v1.0.2/ZAFM-Worship-v1.0.2-release.apk",
                    "size": 9500000
                  }
                ]
              },
              {
                "tag_name": "admin-v2.0.0",
                "name": "ZAFM Admin v2.0.0",
                "draft": false,
                "prerelease": false,
                "assets": [
                  {
                    "name": "ZAFM-Admin-v2.0.0-release.apk",
                    "browser_download_url": "https://github.com/org/ZAFM-mobile/releases/download/admin-v2.0.0/ZAFM-Admin-v2.0.0-release.apk",
                    "size": 8000000
                  }
                ]
              }
            ]
        """.trimIndent()

        val found = AppUpdater.findBestReleaseUpdate(json, "1.0")
        assertNotNull(found)
        assertEquals("worship-v1.0.2", found!!.tagName)
        assertEquals("ZAFM-Worship-v1.0.2-release.apk", found.apkName)
        assertTrue(found.isSignedRelease)
        assertEquals("Client notes", found.releaseNotes)

        assertNull(AppUpdater.findBestReleaseUpdate(json, "1.0.2"))
    }
}
