package com.my.kizzy.feature_rpc_base

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.IdentityHashMap

enum class RpcMode { APP_DETECTION, MEDIA, CUSTOM, CONSOLE, EXPERIMENTAL }

/**
 * Process-local source of truth for the enabled RPC services. All of these services
 * run in the same Android process as the activity. Keep owners separate so an
 * old service's onDestroy cannot clear a newly started service's state.
 */
internal class RpcServiceTracker {
    private val owners = IdentityHashMap<Any, RpcMode>()
    private val mutableModes = MutableStateFlow<Set<RpcMode>>(emptySet())
    val activeModes: StateFlow<Set<RpcMode>> = mutableModes.asStateFlow()

    @Synchronized
    fun started(owner: Any, mode: RpcMode) {
        owners[owner] = mode
        mutableModes.value = owners.values.toSet()
    }

    @Synchronized
    fun stopped(owner: Any) {
        owners.remove(owner)
        mutableModes.value = owners.values.toSet()
    }
}

object RpcServiceState {
    private val tracker = RpcServiceTracker()
    val activeModes = tracker.activeModes

    internal fun started(owner: Any, mode: RpcMode) = tracker.started(owner, mode)
    internal fun stopped(owner: Any) = tracker.stopped(owner)
}
