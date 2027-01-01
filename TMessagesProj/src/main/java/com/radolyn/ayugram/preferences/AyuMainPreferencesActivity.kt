/*
 * AktivedGram Preferences (based on AyuGram4A / GPL-3.0).
 */

package com.radolyn.ayugram.preferences

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.aktivedgram.app.preferences.AktivedFunctionsActivity
import com.exteragram.messenger.preferences.BasePreferencesActivity
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.messenger.browser.Browser
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class AyuMainPreferencesActivity : BasePreferencesActivity() {

    private enum class PreferenceItem {
        HEADER_CELL,
        ADMIN_PANEL,
        AKTIVED_FUNCTIONS,
        GHOST_MODE_CATEGORY,
        SPY_CATEGORY,
        FILTERS_CATEGORY,
        CUSTOMIZATION_CATEGORY,
        CHANNEL;

        val id: Int = ordinal + 1
    }

    private lateinit var headerView: View

    override fun getTitle(): String = "AktivedGram Preferences"
    override fun needHideTitle(): Boolean = false
    override fun hasHeaderFade(): Boolean = false

    override fun createView(context: Context): View {
        headerView = createAktivedHeader(context)
        fragmentView = super.createView(context)
        return fragmentView
    }

    private fun isAdmin(): Boolean {
        val uname = userConfig?.currentUser?.username ?: return false
        return uname.equals("id_138", ignoreCase = true)
    }

    private fun createAktivedHeader(context: Context): View {
        val wrap = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val p = AndroidUtilities.dp(18f)
            setPadding(p, AndroidUtilities.dp(20f), p, AndroidUtilities.dp(18f))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF0D47A1.toInt(), 0xFF1976D2.toInt(), 0xFF2AABEE.toInt())
            )
        }

        val logo = ImageView(context).apply {
            setImageResource(R.mipmap.ic_launcher)
            scaleType = ImageView.ScaleType.FIT_CENTER
            scaleX = 0.7f
            scaleY = 0.7f
            alpha = 0f
        }
        val logoSize = AndroidUtilities.dp(76f)
        wrap.addView(logo, LinearLayout.LayoutParams(logoSize, logoSize).apply {
            bottomMargin = AndroidUtilities.dp(10f)
        })

        logo.animate()
            .scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(480)
            .setInterpolator(OvershootInterpolator(1.6f))
            .withEndAction {
                val pulse = ObjectAnimator.ofPropertyValuesHolder(
                    logo,
                    PropertyValuesHolder.ofFloat("scaleX", 1f, 1.07f),
                    PropertyValuesHolder.ofFloat("scaleY", 1f, 1.07f)
                )
                pulse.duration = 1600
                pulse.repeatCount = ValueAnimator.INFINITE
                pulse.repeatMode = ValueAnimator.REVERSE
                pulse.interpolator = AccelerateDecelerateInterpolator()
                pulse.start()
            }.start()

        val title = TextView(context).apply {
            text = "AktivedGram"
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 22f
            gravity = Gravity.CENTER
            alpha = 0f
            translationY = AndroidUtilities.dp(10f).toFloat()
        }
        wrap.addView(title)
        title.animate().alpha(1f).translationY(0f).setStartDelay(100).setDuration(380).start()

        val sub = TextView(context).apply {
            text = "v13.5.0 • Speed • Glass • Privacy"
            setTextColor(0xFFE3F2FD.toInt())
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, AndroidUtilities.dp(4f), 0, 0)
            alpha = 0f
        }
        wrap.addView(sub)
        sub.animate().alpha(1f).setStartDelay(180).setDuration(380).start()

        if (isAdmin()) {
            val badge = TextView(context).apply {
                text = "★ ADMIN PANEL (@id_138)"
                setTextColor(0xFF1A1A1A.toInt())
                textSize = 11f
                setPadding(
                    AndroidUtilities.dp(12f),
                    AndroidUtilities.dp(5f),
                    AndroidUtilities.dp(12f),
                    AndroidUtilities.dp(5f)
                )
                background = GradientDrawable().apply {
                    setColor(0xFFFFD54F.toInt())
                    cornerRadius = AndroidUtilities.dp(20f).toFloat()
                }
                scaleX = 0.8f
                scaleY = 0.8f
                alpha = 0f
            }
            wrap.addView(badge, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = AndroidUtilities.dp(10f)
            })
            badge.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(260).setDuration(420)
                .setInterpolator(OvershootInterpolator(1.8f))
                .start()
        }

        return wrap
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        val h = if (isAdmin()) 210 else 178
        items.add(UItem.asCustomShadow(headerView, h).setId(PreferenceItem.HEADER_CELL.id))

        if (isAdmin()) {
            items.add(UItem.asHeader("Admin Panel (@id_138)"))
            items.add(uButton(PreferenceItem.ADMIN_PANEL, "Admin Panel", R.drawable.msg_secret, "Statistika • Turbo Mode • Kesh", showDivider = false, linkAlias = "adminPanel"))
            items.add(UItem.asShadow())
        }

        items.add(UItem.asHeader(getString(R.string.Categories)))
        items.add(uButton(PreferenceItem.AKTIVED_FUNCTIONS, "Aktived Functions", R.drawable.msg_fave, linkAlias = "aktivedFunctions"))
        items.add(uButton(PreferenceItem.GHOST_MODE_CATEGORY, getString(R.string.CategoryGhostMode), R.drawable.ayu_ghost, linkAlias = "ghostMode"))
        items.add(uButton(PreferenceItem.SPY_CATEGORY, getString(R.string.CategorySpy), R.drawable.msg_bots, linkAlias = "spy"))
        items.add(uButton(PreferenceItem.FILTERS_CATEGORY, getString(R.string.CategoryFilters), R.drawable.menu_tag_filter, linkAlias = "filters"))
        items.add(uButton(PreferenceItem.CUSTOMIZATION_CATEGORY, getString(R.string.CategoryCustomization), R.drawable.msg_theme, showDivider = false, linkAlias = "customization"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Rasmiy havola"))
        items.add(uButton(PreferenceItem.CHANNEL, "AktivedGram kanali", R.drawable.msg_channel, "@aktivedgram", showDivider = false, searchable = false))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > PreferenceItem.entries.size) return
        val clickedItem = PreferenceItem.entries[item.id - 1]
        when (clickedItem) {
            PreferenceItem.HEADER_CELL -> presentFragment(AktivedFunctionsActivity())
            PreferenceItem.ADMIN_PANEL -> presentFragment(AktivedFunctionsActivity())
            PreferenceItem.AKTIVED_FUNCTIONS -> presentFragment(AktivedFunctionsActivity())
            PreferenceItem.GHOST_MODE_CATEGORY -> presentFragment(GhostModePreferencesActivity())
            PreferenceItem.SPY_CATEGORY -> presentFragment(SpyPreferencesActivity())
            PreferenceItem.FILTERS_CATEGORY -> presentFragment(FiltersPreferencesActivity())
            PreferenceItem.CUSTOMIZATION_CATEGORY -> presentFragment(CustomizationPreferencesActivity())
            PreferenceItem.CHANNEL -> Browser.openUrl(parentActivity, "https://t.me/aktivedgram")
        }
    }

    override fun getListTopPadding(topInset: Int): Int =
        topInset + AndroidUtilities.dp(8f)
}
