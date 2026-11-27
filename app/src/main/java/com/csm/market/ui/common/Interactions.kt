package com.csm.market.ui.common

import android.view.MotionEvent
import android.view.View
import android.view.animation.OvershootInterpolator

/**
 * 全 App 共用的「按压反馈」。
 *
 * 为什么不用 ripple 就够了：系统 ripple 在浅色卡片上几乎看不见，
 * 而这里做了缩放，手指按下时控件会真的「陷下去」一点点，松手回弹带一点过冲，
 * 这种物理感是纯颜色变化给不了的。
 *
 * 注意所有监听器都返回 false：只负责动画，不消费事件，点击仍然照常触发。
 */
object Interactions {

    private const val PRESSED_SCALE = 0.95f
    private const val PRESS_MS = 90L
    private const val RELEASE_MS = 180L

    fun pressScale(vararg views: View) {
        views.forEach { view ->
            view.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> v.animate()
                        .scaleX(PRESSED_SCALE)
                        .scaleY(PRESSED_SCALE)
                        .setDuration(PRESS_MS)
                        .start()

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(RELEASE_MS)
                        .setInterpolator(OvershootInterpolator(2.2f))
                        .start()
                }
                false
            }
        }
    }

    /** 底部导航切换时，图标先放大再回弹，给「切页」一个明确的落点。 */
    fun bounce(view: View?) {
        view ?: return
        view.animate()
            .scaleX(1.16f)
            .scaleY(1.16f)
            .setDuration(110)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220)
                    .setInterpolator(OvershootInterpolator(2.6f))
                    .start()
            }
            .start()
    }
}