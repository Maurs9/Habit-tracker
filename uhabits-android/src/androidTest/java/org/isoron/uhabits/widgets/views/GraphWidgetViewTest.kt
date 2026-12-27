package org.isoron.uhabits.widgets.views

import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.View.MeasureSpec
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import org.isoron.uhabits.BaseViewTest
import org.isoron.uhabits.R
import org.isoron.uhabits.core.preferences.WidgetPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@MediumTest
class GraphWidgetViewTest : BaseViewTest() {
    @Test
    fun titleStaysClearOfSettingsButton() {
        val view = render(showSettings = true)
        val title = view.findViewById<TextView>(R.id.title)
        val text = Rect(title.paddingLeft, 0, title.width - title.paddingRight, title.height)
        view.offsetDescendantRectToMyCoords(title, text)

        // The button is a sibling overlay in the wrapper; its circle is inset 6dp.
        val wrapper = LayoutInflater.from(targetContext).inflate(R.layout.widget_wrapper, null) as ViewGroup
        val button = wrapper.findViewById<View>(R.id.widgetSettings)
        button.visibility = View.VISIBLE
        layout(wrapper)
        val circleLeft = button.left + dpToPixels(6).toInt()

        assertTrue("title ends at ${text.right}, button starts at $circleLeft", text.right <= circleLeft)
    }

    @Test
    fun shortNameStaysOnOneLineOnSmallWidgets() {
        val view = render(showSettings = true, name = "UpgradeTest", sizeDp = 125)
        assertEquals(1, view.findViewById<TextView>(R.id.title).lineCount)
    }

    @Test
    fun shortNameStaysCentered() {
        val title = render(showSettings = true, name = "Run").findViewById<TextView>(R.id.title)
        assertEquals(0, title.paddingLeft)
        assertEquals(0, title.paddingRight)
    }

    @Test
    fun titleUsesFullWidthWithoutSettingsButton() {
        val title = render(showSettings = false).findViewById<TextView>(R.id.title)
        assertEquals(0, title.paddingLeft)
        assertEquals(0, title.paddingRight)
    }

    private fun render(
        showSettings: Boolean,
        name: String = "A habit name long enough to reach both edges",
        sizeDp: Int = 160
    ): GraphWidgetView {
        setTheme(R.style.WidgetTheme)
        val view = GraphWidgetView(targetContext, View(targetContext))
        view.setTitle(name)
        view.applyOptions(WidgetPreferences.Options(showSettings = showSettings))
        layout(view, sizeDp)
        return view
    }

    private fun layout(view: View, sizeDp: Int = 160) {
        val size = dpToPixels(sizeDp).toInt()
        val spec = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)
        view.measure(spec, spec)
        view.layout(0, 0, size, size)
    }
}
