package com.my.kizzy.feature_rpc_base

import org.junit.Assert.assertEquals
import org.junit.Test

class RpcServiceTrackerTest {
    @Test
    fun reopeningHomeReadsCurrentServiceState() {
        val tracker = RpcServiceTracker()
        val owner = Any()
        assertEquals(emptySet<RpcMode>(), tracker.activeModes.value)
        tracker.started(owner, RpcMode.MEDIA)
        // A returning screen gets current state, not a snapshot from before navigation.
        assertEquals(setOf(RpcMode.MEDIA), tracker.activeModes.value)
        assertEquals(setOf(RpcMode.MEDIA), tracker.activeModes.value)
        tracker.stopped(owner)
        assertEquals(emptySet<RpcMode>(), tracker.activeModes.value)
    }

    @Test
    fun oldServiceDestroyDoesNotClearNewService() {
        val tracker = RpcServiceTracker()
        val old = Any()
        val new = Any()
        tracker.started(old, RpcMode.APP_DETECTION)
        tracker.started(new, RpcMode.EXPERIMENTAL)
        tracker.stopped(old)
        assertEquals(setOf(RpcMode.EXPERIMENTAL), tracker.activeModes.value)
    }

    @Test
    fun restartingSameModeKeepsItEnabledUntilNewOwnerStops() {
        val tracker = RpcServiceTracker()
        val old = Any()
        val replacement = Any()
        tracker.started(old, RpcMode.MEDIA)
        tracker.started(replacement, RpcMode.MEDIA)
        tracker.stopped(old)
        assertEquals(setOf(RpcMode.MEDIA), tracker.activeModes.value)
        tracker.stopped(replacement)
        assertEquals(emptySet<RpcMode>(), tracker.activeModes.value)
    }

    @Test
    fun customAndConsoleHaveDistinctStatesEvenWithSameService() {
        val tracker = RpcServiceTracker()
        val owner = Any()
        tracker.started(owner, RpcMode.CUSTOM)
        assertEquals(setOf(RpcMode.CUSTOM), tracker.activeModes.value)
        tracker.started(owner, RpcMode.CONSOLE)
        assertEquals(setOf(RpcMode.CONSOLE), tracker.activeModes.value)
        tracker.stopped(owner)
        assertEquals(emptySet<RpcMode>(), tracker.activeModes.value)
    }
}
