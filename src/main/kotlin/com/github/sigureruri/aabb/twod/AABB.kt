package com.github.sigureruri.aabb.twod

data class AABB(val minX: Double, val minY: Double, val maxX: Double, val maxY: Double) {
    fun intersects(other: AABB): Boolean {
        return minX <= other.maxX && maxX >= other.minX &&
                minY <= other.maxY && maxY >= other.minY
    }
}