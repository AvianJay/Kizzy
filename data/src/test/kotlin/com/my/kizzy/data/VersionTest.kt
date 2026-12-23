package com.my.kizzy.data

import com.my.kizzy.domain.model.Version
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {
    @Test
    fun comparesForkPrereleasesAndStableReleases() {
        assertTrue(Version("6.3-social-sdk-beta.1") > Version("6.2"))
        assertTrue(Version("v6.3-social-sdk-beta.2") > Version("6.3-social-sdk-beta.1"))
        assertTrue(Version("6.3-social-sdk-beta.10") > Version("6.3-social-sdk-beta.2"))
        assertTrue(Version("6.3") > Version("6.3-social-sdk-beta.10"))
        assertTrue(Version("6.3.1") > Version("6.3"))
        assertEquals(0, Version("v6.3-social-sdk-beta.1").compareTo(Version("6.3-social-sdk-beta.1")))
    }
}
