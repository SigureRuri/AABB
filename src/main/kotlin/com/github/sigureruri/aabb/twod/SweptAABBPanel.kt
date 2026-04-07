package com.github.sigureruri.aabb.twod

import com.github.sigureruri.aabb.twod.`object`.AbstractObject
import com.github.sigureruri.aabb.twod.`object`.Box
import com.github.sigureruri.aabb.twod.`object`.Player
import com.github.sigureruri.aabb.twod.`object`.Wall
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import javax.swing.JPanel
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.math.max
import kotlin.random.Random

class SweptAABBPanel : JPanel() {
    private val gameObjects = mutableListOf<AbstractObject>()
    private val player = Player(400.0, 250.0, 30.0, 30.0)

    init {
        gameObjects.add(player)

        gameObjects.add(Wall(300.0, 200.0, 50.0, 150.0))
        gameObjects.add(Wall(600.0, 100.0, 100.0, 50.0))

        // 動くボックスを配置
        for (i in 0..10) {
            gameObjects.add(
                Box(
                    Random.nextDouble() * 600 + 50,
                    Random.nextDouble() * 300 + 50,
                    Random.nextDouble() * 30 + 20,
                    Random.nextDouble() * 30 + 20
                )
            )
        }

        // キー入力の設定
        isFocusable = true
        SwingUtilities.invokeLater { requestFocusInWindow() }
        addKeyListener(object : KeyAdapter() {
            override fun keyPressed(e: KeyEvent) {
                when (e.keyCode) {
                    KeyEvent.VK_W -> player.up = true
                    KeyEvent.VK_S -> player.down = true
                    KeyEvent.VK_A -> player.left = true
                    KeyEvent.VK_D -> player.right = true
                    KeyEvent.VK_UP -> player.speed += 1.0
                    KeyEvent.VK_DOWN -> player.speed = max(1.0, player.speed - 1.0)
                }
            }

            override fun keyReleased(e: KeyEvent) {
                when (e.keyCode) {
                    KeyEvent.VK_W -> player.up = false
                    KeyEvent.VK_S -> player.down = false
                    KeyEvent.VK_A -> player.left = false
                    KeyEvent.VK_D -> player.right = false
                }
            }
        })

        // 60FPSで更新するタイマー
        Timer(16) {
            updateSimulation()
            repaint()
        }.start()
    }

    private fun updateSimulation() {
        // 物理演算の安定性を高めるため、1フレーム(1/60秒)を固定のサブステップに分割する
        // Swept AABBにより貫通は防がれるが、複数オブジェクトの連鎖的な衝突(玉突き)を正確に処理するため
        val subSteps = 4
        val dt = 1.0 / subSteps

        repeat(subSteps) {
            gameObjects.forEach { it.update() }

            // 衝突判定アルゴリズムを実行
            PhysicsEngine.checkCollisions(gameObjects, dt)
        }
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2d = g as Graphics2D
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        // 背景
        g2d.color = Color.WHITE
        g2d.fillRect(0, 0, width, height)

        // 1. オブジェクトの描画
        gameObjects.forEach { drawObject(it, g2d) }

        // 2. 下部の情報エリア（Sweep AABBの視覚化）
        drawSweepAxis(g2d)
    }

    private fun getBaseColor(obj: AbstractObject): Color {
        return when (obj) {
            is Player -> Color(50, 200, 50) // 緑色
            is Box -> Color(100, 150, 255)
            is Wall -> Color.DARK_GRAY
            else -> Color.LIGHT_GRAY
        }
    }

    private fun drawObject(obj: AbstractObject, g: Graphics2D) {
        g.color = if (obj.isColliding) Color.RED else getBaseColor(obj)
        g.fillRect(obj.x.toInt(), obj.y.toInt(), obj.width.toInt(), obj.height.toInt())
        g.color = Color.BLACK
        g.drawRect(obj.x.toInt(), obj.y.toInt(), obj.width.toInt(), obj.height.toInt())
    }

    private fun drawSweepAxis(g: Graphics2D) {
        val axisY = height - 50

        // 区切り線
        g.color = Color.LIGHT_GRAY
        g.drawLine(0, height - 100, width, height - 100)

        // テキスト
        g.color = Color.BLACK
        g.drawString("X軸への投影 (Sweep AABBの視覚化)", 10, height - 80)
        
        // プレイヤーの現在のスピードを表示
        g.color = Color(50, 150, 50)
        g.drawString("Player Speed: ${player.speed.toInt()} (Up/Down to change)", 250, height - 80)
        
        g.drawLine(10, axisY, width - 10, axisY)

        // 各オブジェクトのX区間を描画
        val sorted = gameObjects.sortedBy { it.aabb.minX }

        for ((index, obj) in sorted.withIndex()) {
            val minX = obj.aabb.minX.toInt()
            val maxX = obj.aabb.maxX.toInt()

            // 少しずつY座標をずらして見やすくする
            val yOffset = axisY - (index % 4) * 8

            // 衝突している区間は赤、それ以外はオブジェクトのベースカラー
            g.color = if (obj.isColliding) Color.RED else getBaseColor(obj)

            // X区間の線を描画
            g.stroke = BasicStroke(3f)
            g.drawLine(minX, yOffset, maxX, yOffset)

            // 投影を示す点線を描画（オブジェクトの中心付近からX軸へ）
            val stroke = BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, floatArrayOf(5f), 0f)
            g.stroke = stroke
            g.color = Color(150, 150, 150, 100)
            g.drawLine(minX, obj.y.toInt() + obj.height.toInt(), minX, yOffset)
            g.drawLine(maxX, obj.y.toInt() + obj.height.toInt(), maxX, yOffset)
        }
    }
}