package com.my.kizzy.data.get_current_data.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaPlaybackEndDelayTest {
    @Test
    fun schedulesRecheckUsingMonotonicTimeAndSpeed() {
        assertEquals(6000L, mediaPlaybackEndDelay(10000, 2000, 2f, 1000, 2000))
    }

    @Test
    fun clearsExpiredOrCompletedTrack() {
        assertEquals(0L, mediaPlaybackEndDelay(10000, 2000, 1f, 1000, 12000))
        assertEquals(0L, mediaPlaybackEndDelay(10000, 10000, 1f, 1000, 2000))
    }

    @Test
    fun rejectsUnusablePlaybackTimelines() {
        assertNull(mediaPlaybackEndDelay(0, 0, 1f, 1000, 2000))
        assertNull(mediaPlaybackEndDelay(10000, 2000, 0f, 1000, 2000))
        assertNull(mediaPlaybackEndDelay(10000, 2000, Float.NaN, 1000, 2000))
        assertNull(mediaPlaybackEndDelay(10000, 2000, 1f, 3000, 2000))
    }
}
