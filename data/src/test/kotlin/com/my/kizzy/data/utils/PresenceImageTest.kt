package com.my.kizzy.data.utils

import java.net.URI
import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceImageTest {
    private val relay = "https://dccdngen.avianjay.sbs/"

    private fun assertRelayed(input: String, original: String) {
        val actual = requireNotNull(input.toPresenceImage())
        assertTrue(actual.startsWith(relay))
        // The Worker reads only the outer URL path, decoding it once.
        val outer = URI(actual)
        assertNull(outer.rawQuery)
        assertNull(outer.rawFragment)
        assertEquals(original, URLDecoder.decode(outer.rawPath.removePrefix("/"), "UTF-8"))
        assertEquals(actual, actual.toPresenceImage()) // No double wrapping.
    }

    @Test
    fun refreshesLegacyUploadedAttachmentPaths() {
        val relative = "attachments/123/456/icon.png"
        assertRelayed(relative, "https://cdn.discordapp.com/$relative")
        assertRelayed("mp:$relative", "https://cdn.discordapp.com/$relative")
    }

    @Test
    fun preservesSignaturesAndEncodedFileNamesForBothDiscordHosts() {
        val cdn = "https://cdn.discordapp.com/attachments/123/456/a%20b.png?ex=123&is=456&hm=abc"
        val media = "https://media.discordapp.net/attachments/123/456/cover.png?ex=123&width=128"
        assertRelayed(cdn, cdn)
        assertRelayed(media, media)
    }

    @Test
    fun leavesOtherUrlsAndStableDiscordAssetsAlone() {
        val unchanged = listOf(
            "https://i.imgur.com/cover.png",
            "https://cdn.discordapp.com/avatars/123/avatar.png",
            "https://cdn.discordapp.com/app-assets/123/icon.png",
            "https://cdn.discordapp.com/ephemeral-attachments/123/456/temporary.png",
            "https://cdn.discordapp.com.evil.example/attachments/123/456/icon.png",
            "https://cdn.discordapp.com@evil.example/attachments/123/456/icon.png",
            "https://evil.example/?url=https://cdn.discordapp.com/attachments/123/456/icon.png",
            "asset_key",
        )
        unchanged.forEach { assertEquals(it, it.toPresenceImage()) }
        assertEquals("https://cdn.discordapp.com/ephemeral-attachments/123/456/a.png",
            "mp:ephemeral-attachments/123/456/a.png".toPresenceImage())
        assertNull("".toPresenceImage())
        assertNull("external/legacy-proxy-path".toPresenceImage())
    }
}
