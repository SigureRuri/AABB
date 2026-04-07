package com.github.sigureruri.aabb.twod.`object`

class Player(x: Double, y: Double, width: Double, height: Double) :
    AbstractObject(x, y, width, height, false, 0.0) {

    var speed: Double = 3.0
    var up = false
    var down = false
    var left = false
    var right = false

    override fun update() {
        // キー入力に基づいて速度を決定
        vx = 0.0
        vy = 0.0
        if (up) vy -= speed
        if (down) vy += speed
        if (left) vx -= speed
        if (right) vx += speed
    }
}