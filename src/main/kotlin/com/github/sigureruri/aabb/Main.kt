package com.github.sigureruri.aabb

import com.github.sigureruri.aabb.twod.SweptAABBPanel
import javax.swing.JFrame
import javax.swing.SwingUtilities

fun main() {
    SwingUtilities.invokeLater {
        val frame = JFrame("Sweep AABB (Sweep and Prune) Visualizer")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.setSize(800, 600)
        frame.isResizable = false
        frame.add(SweptAABBPanel())
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}