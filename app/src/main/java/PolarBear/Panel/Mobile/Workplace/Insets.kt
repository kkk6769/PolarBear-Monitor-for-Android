package PolarBear.Panel.Mobile.Workplace

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * 把系统栏（状态栏 + 导航栏）的 inset 应用为 view 的 padding，
 * 避免 edge-to-edge 下顶部内容被状态栏盖住、点不到。
 */
fun applySystemBarsPadding(view: View) {
    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        WindowInsetsCompat.CONSUMED
    }
}
