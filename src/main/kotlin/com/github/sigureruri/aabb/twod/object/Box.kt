package com.github.sigureruri.aabb.twod.`object`

import kotlin.random.Random

class Box(x: Double, y: Double, width: Double, height: Double) :
    AbstractObject(x, y, width, height, false, 1.0) {

    init {
        vx = (Random.nextDouble() * 4) - 2
        vy = (Random.nextDouble() * 4) - 2
    }

    override fun update() {
        // 移動処理と壁バウンド処理はPhysicsEngine (SweptAABB) に任せるため、ここでは何もしない
    }
}