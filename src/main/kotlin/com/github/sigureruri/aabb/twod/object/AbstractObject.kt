package com.github.sigureruri.aabb.twod.`object`

import com.github.sigureruri.aabb.twod.AABB

abstract class AbstractObject(
    var x: Double,
    var y: Double,
    var width: Double,
    var height: Double,
    val isStatic: Boolean = false,
    val bounciness: Double = 1.0
) {
    var vx: Double = 0.0
    var vy: Double = 0.0

    var isColliding: Boolean = false

    val aabb: AABB
        get() = AABB(x, y, x + width, y + height)

    abstract fun update()
}