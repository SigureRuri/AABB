package com.github.sigureruri.aabb.twod

import com.github.sigureruri.aabb.twod.`object`.AbstractObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class SweptAABBResult(val time: Double, val normalX: Double, val normalY: Double)

object PhysicsEngine {
    
    /**
     * 動いているオブジェクトaと、他のオブジェクトbに対するSwept AABBアルゴリズム
     */
    fun sweptAABB(a: AbstractObject, vxa: Double, vya: Double, b: AbstractObject, vxb: Double, vyb: Double): SweptAABBResult {
        val aabbA = a.aabb
        val aabbB = b.aabb
        
        // 相対速度
        val rvx = vxa - vxb
        val rvy = vya - vyb
        
        val xInvEntry: Double
        val yInvEntry: Double
        val xInvExit: Double
        val yInvExit: Double
        
        if (rvx > 0.0) {
            xInvEntry = aabbB.minX - aabbA.maxX
            xInvExit = aabbB.maxX - aabbA.minX
        } else {
            xInvEntry = aabbB.maxX - aabbA.minX
            xInvExit = aabbB.minX - aabbA.maxX
        }
        
        if (rvy > 0.0) {
            yInvEntry = aabbB.minY - aabbA.maxY
            yInvExit = aabbB.maxY - aabbA.minY
        } else {
            yInvEntry = aabbB.maxY - aabbA.minY
            yInvExit = aabbB.minY - aabbA.maxY
        }
        
        val xEntry: Double
        val yEntry: Double
        val xExit: Double
        val yExit: Double
        
        if (rvx == 0.0) {
            xEntry = Double.NEGATIVE_INFINITY
            xExit = Double.POSITIVE_INFINITY
        } else {
            xEntry = xInvEntry / rvx
            xExit = xInvExit / rvx
        }
        
        if (rvy == 0.0) {
            yEntry = Double.NEGATIVE_INFINITY
            yExit = Double.POSITIVE_INFINITY
        } else {
            yEntry = yInvEntry / rvy
            yExit = yInvExit / rvy
        }
        
        val entryTime = max(xEntry, yEntry)
        val exitTime = min(xExit, yExit)
        
        if (entryTime > exitTime || xEntry < 0.0 && yEntry < 0.0 || xEntry > 1.0 || yEntry > 1.0) {
            return SweptAABBResult(1.0, 0.0, 0.0)
        }
        
        val normalX: Double
        val normalY: Double
        if (xEntry > yEntry) {
            normalY = 0.0
            normalX = if (xInvEntry < 0.0) 1.0 else -1.0
        } else {
            normalX = 0.0
            normalY = if (yInvEntry < 0.0) 1.0 else -1.0
        }
        
        return SweptAABBResult(entryTime, normalX, normalY)
    }

    /** 
     * Swept AABB アルゴリズムによる衝突判定と移動の適用
     */
    fun checkCollisions(objects: List<AbstractObject>, dt: Double) {
        // 1. 全オブジェクトの衝突フラグをリセット
        objects.forEach { it.isColliding = false }

        // 2. 移動を行うためのSweptAABBループ
        for (obj in objects) {
            if (obj.isStatic) continue

            var currentVx = obj.vx * dt
            var currentVy = obj.vy * dt
            
            // 最大3回のバウンドまで処理（無限ループ防止）
            for (step in 0 until 3) {
                var firstCollisionTime = 1.0
                var normalX = 0.0
                var normalY = 0.0
                var hitObject: AbstractObject? = null
                
                // Sweep and Prune for Broadphase (軌跡AABBで判定)
                val objSweptAABB = AABB(
                    min(obj.x, obj.x + currentVx),
                    min(obj.y, obj.y + currentVy),
                    max(obj.x + obj.width, obj.x + obj.width + currentVx),
                    max(obj.y + obj.height, obj.y + obj.height + currentVy)
                )

                for (other in objects) {
                    if (obj === other) continue
                    
                    val otherCurrentVx = if (other.isStatic) 0.0 else (other.vx * dt)
                    val otherCurrentVy = if (other.isStatic) 0.0 else (other.vy * dt)
                    
                    val otherSweptAABB = AABB(
                        min(other.x, other.x + otherCurrentVx),
                        min(other.y, other.y + otherCurrentVy),
                        max(other.x + other.width, other.x + other.width + otherCurrentVx),
                        max(other.y + other.height, other.y + other.height + otherCurrentVy)
                    )

                    // Broadphase: 軌跡AABB同士が交差しているか？
                    if (objSweptAABB.intersects(otherSweptAABB)) {
                        // Narrowphase: Swept AABBによる正確な衝突時間(TOI)の計算
                        val result = sweptAABB(obj, currentVx, currentVy, other, otherCurrentVx, otherCurrentVy)
                        if (result.time < firstCollisionTime) {
                            firstCollisionTime = result.time
                            normalX = result.normalX
                            normalY = result.normalY
                            hitObject = other
                        }
                    }
                }
                
                // 衝突時間分だけ移動
                obj.x += currentVx * firstCollisionTime
                obj.y += currentVy * firstCollisionTime
                
                if (hitObject != null) {
                    obj.isColliding = true
                    hitObject.isColliding = true
                    
                    // 残りの移動量を計算
                    val remainingTime = 1.0 - firstCollisionTime
                    
                    if (!hitObject.isStatic) {
                        // 動的オブジェクト（Boxなど）同士の場合、衝突した軸の速度を相手に渡して押し出す
                        if (abs(normalX) > 0.0) {
                            val temp = obj.vx
                            obj.vx = hitObject.vx
                            hitObject.vx = temp
                            
                            currentVx = obj.vx * dt * remainingTime
                            currentVy *= remainingTime
                        }
                        if (abs(normalY) > 0.0) {
                            val temp = obj.vy
                            obj.vy = hitObject.vy
                            hitObject.vy = temp
                            
                            currentVx *= remainingTime
                            currentVy = obj.vy * dt * remainingTime
                        }
                    } else {
                        // 静的オブジェクト（壁など）の場合、bouncinessに基づいて反発または滑り移動
                        if (abs(normalX) > 0.0) {
                            currentVx = -currentVx * obj.bounciness
                            currentVy *= remainingTime
                            obj.vx = currentVx / dt
                        }
                        if (abs(normalY) > 0.0) {
                            currentVx *= remainingTime
                            currentVy = -currentVy * obj.bounciness
                            obj.vy = currentVy / dt
                        }
                    }
                } else {
                    break // 衝突がなければ終了
                }
            }
            
            // 画面端の判定
            if (obj.x < 0) { obj.x = 0.0; obj.vx = abs(obj.vx) * obj.bounciness; obj.isColliding = true }
            if (obj.y < 0) { obj.y = 0.0; obj.vy = abs(obj.vy) * obj.bounciness; obj.isColliding = true }
            if (obj.x + obj.width > 800) { obj.x = 800.0 - obj.width; obj.vx = -abs(obj.vx) * obj.bounciness; obj.isColliding = true }
            if (obj.y + obj.height > 600) { obj.y = 600.0 - obj.height; obj.vy = -abs(obj.vy) * obj.bounciness; obj.isColliding = true }
        }

        // 現在重なっているものがあればisCollidingをtrueにする（停止中や初期配置での重なりを視覚化するため）
        for (i in objects.indices) {
            for (j in i + 1 until objects.size) {
                if (objects[i].aabb.intersects(objects[j].aabb)) {
                    objects[i].isColliding = true
                    objects[j].isColliding = true
                }
            }
        }
    }
}
