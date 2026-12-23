// Based on https://github.com/Ashinch/ReadYou/blob/main/app/src/main/java/me/ash/reader/data/model/general/Version.kt

package com.my.kizzy.domain.model

import com.my.kizzy.domain.model.release.Release

/** Supports two- or three-part versions, optional v prefix, and prerelease identifiers. */
class Version(numbers: List<String>) {
    private val value = numbers.joinToString(".").trim().removePrefix("v").substringBefore("+")
    private val core = value.substringBefore("-").split(".")
    private val major = core.getOrNull(0)?.toIntOrNull() ?: 0
    private val minor = core.getOrNull(1)?.toIntOrNull() ?: 0
    private val patch = core.getOrNull(2)?.toIntOrNull() ?: 0
    private val prerelease = value.substringAfter("-", "").split(".").filter { it.isNotEmpty() }

    constructor() : this(listOf())
    constructor(string: String?) : this(string?.split(".") ?: listOf())

    override fun toString(): String = buildString {
        append("$major.$minor")
        if (core.size > 2) append(".$patch")
        if (prerelease.isNotEmpty()) append("-" + prerelease.joinToString("."))
    }

    operator fun compareTo(other: Version): Int {
        val coreComparison = compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })
        if (coreComparison != 0) return coreComparison
        if (prerelease.isEmpty() && other.prerelease.isNotEmpty()) return 1
        if (prerelease.isNotEmpty() && other.prerelease.isEmpty()) return -1
        for ((left, right) in prerelease.zip(other.prerelease)) {
            val a = left.toLongOrNull()
            val b = right.toLongOrNull()
            val comparison = when {
                a != null && b != null -> a.compareTo(b)
                a != null -> -1
                b != null -> 1
                else -> left.compareTo(right)
            }
            if (comparison != 0) return comparison
        }
        return prerelease.size.compareTo(other.prerelease.size)
    }

    fun whetherNeedUpdate(current: Version): Boolean = this > current
}

fun String?.toVersion(): Version = Version(this)

fun Release.toVersion(): Version = Version(tagName)
