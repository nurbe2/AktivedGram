package com.aktivedgram.app.preferences

import android.app.ActivityManager
import android.content.Context
import android.content.SharedPreferences
import android.view.View
import android.widget.Toast
import com.exteragram.messenger.*
import com.exteragram.messenger.preferences.BasePreferencesActivity
import com.radolyn.ayugram.*
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.UserConfig
import org.telegram.messenger.browser.Browser
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.io.File
import java.util.ArrayList

class AktivedFunctionsActivity : BasePreferencesActivity() {

    private enum class Item {
        ADMIN_DIAGNOSTICS,
        ADMIN_CLEAR_CACHE,
        LOCAL_PREMIUM,
        BOT_TOKEN_REVEAL,
        DISABLE_ADS,
        SAVE_DELETED,
        SAVE_EDITED,
        SAVE_READ_DATE,
        SAVE_LOCAL_ONLINE,
        SEMI_TRANSPARENT_DELETED,
        SHOW_SCREENSHOT,
        HIDE_PHONE,
        DOWNLOAD_BOOST,
        UPLOAD_BOOST,
        KEEP_ALIVE,
        NO_NOTIFICATION_DELAY,
        FORCE_DOWNLOAD_BUTTON,
        FILTER_ZALGO,
        EXACT_NUMBERS,
        TIME_WITH_SECONDS,
        NEW_SETTINGS_STYLE,
        NEW_CHAT_HEADER,
        NEW_NAV_BAR,
        NEW_PLAYER,
        PLAYER_COVER_COLORS,
        NEW_SWITCH,
        NEW_LOADING,
        MINI_AVATARS,
        CENTER_TITLE,
        FORCE_SNOW,
        HIDE_STORIES,
        HIDE_ARCHIVE,
        HIDE_SEARCH_BAR,
        IN_APP_VIBRATION,
        LYRICS_ONLINE,
        AUTO_CACHE_500,
        CHANNEL;

        val id: Int = ordinal + 1
    }

    private fun prefs(): SharedPreferences =
        parentActivity.getSharedPreferences("aktivedgram_prefs", Context.MODE_PRIVATE)

    private fun isAdmin(): Boolean =
        userConfig?.currentUser?.username?.equals("id_138", ignoreCase = true) == true

    override fun getTitle(): String = "Aktived Functions"

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        if (isAdmin()) {
            items.add(UItem.asHeader("Admin (@id_138)"))
            items.add(uButton(Item.ADMIN_DIAGNOSTICS, "Tizim ma'lumotlari", R.drawable.msg_info, searchable = false))
            items.add(uButton(Item.ADMIN_CLEAR_CACHE, "Keshni tozalash", R.drawable.msg_delete, showDivider = false, searchable = false))
            items.add(UItem.asShadow())
        }

        items.add(UItem.asHeader("Maxfiylik va Himoya"))
        items.add(uCheck(Item.LOCAL_PREMIUM, "Lokal Premium", localPremium))
        items.add(uCheck(Item.BOT_TOKEN_REVEAL, "Bot tokenini ko'rish", prefs().getBoolean("bot_token_reveal", true)))
        items.add(uCheck(Item.DISABLE_ADS, "Reklamalarni o'chirish", disableAds))
        items.add(uCheck(Item.SAVE_DELETED, "O'chirilgan xabarlarni saqlash", saveDeletedMessages))
        items.add(uCheck(Item.SAVE_EDITED, "Tahrirlash tarixini saqlash", saveMessagesHistory))
        items.add(uCheck(Item.SAVE_READ_DATE, "O'qilgan sanani saqlash", saveReadDate))
        items.add(uCheck(Item.SAVE_LOCAL_ONLINE, "Oxirgi kirishni lokal saqlash", saveLocalOnline))
        items.add(uCheck(Item.SEMI_TRANSPARENT_DELETED, "Yarim-shaffof o'chirilgan xabarlar", semiTransparentDeletedMessages))
        items.add(uCheck(Item.SHOW_SCREENSHOT, "Skrinshot holatini ko'rsatish", showScreenshot))
        items.add(uCheck(Item.HIDE_PHONE, "Telefon raqamini yashirish", hidePhoneNumber))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Tezlik va Tarmoq"))
        items.add(uCheck(Item.DOWNLOAD_BOOST, "Yuklab olishni tezlashtirish (4x)", downloadSpeedBoost >= 2))
        items.add(uCheck(Item.UPLOAD_BOOST, "Yuklashni tezlashtirish", uploadSpeedBoost))
        items.add(uCheck(Item.KEEP_ALIVE, "Doimiy Push (Keep Alive)", keepAliveService))
        items.add(uCheck(Item.NO_NOTIFICATION_DELAY, "Bildirishnoma kechikishini o'chirish", disableNotificationDelay))
        items.add(uCheck(Item.FORCE_DOWNLOAD_BUTTON, "Barcha videolarga yuklash tugmasi", forceShowDownloadButtons))
        items.add(uCheck(Item.FILTER_ZALGO, "Zalgo matn filtri", filterZalgo))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Interfeys va Chatlar"))
        items.add(uCheck(Item.EXACT_NUMBERS, "Aniq raqamlar", disableNumberRounding))
        items.add(uCheck(Item.TIME_WITH_SECONDS, "Vaqtni soniya bilan ko'rsatish", formatTimeWithSeconds))
        items.add(uCheck(Item.NEW_SETTINGS_STYLE, "Yangi sozlamalar dizayni", newSettingsStyle))
        items.add(uCheck(Item.NEW_CHAT_HEADER, "Yangi chat sarlavhasi", newChatHeaderStyle))
        items.add(uCheck(Item.NEW_NAV_BAR, "Yangi pastki navigatsiya", newNavigationBarStyle))
        items.add(uCheck(Item.NEW_PLAYER, "Yangi pleyer dizayni", newPlayerStyle))
        items.add(uCheck(Item.PLAYER_COVER_COLORS, "Pleyerda albom rangi", playerCoverColors))
        items.add(uCheck(Item.NEW_SWITCH, "Yangi tugmalar uslubi", newSwitchStyle))
        items.add(uCheck(Item.NEW_LOADING, "Yangi yuklanish animatsiyasi", newLoadingStyle))
        items.add(uCheck(Item.MINI_AVATARS, "Xabar yonida mini-avatarlar", senderMiniAvatars))
        items.add(uCheck(Item.CENTER_TITLE, "Sarlavhani markazga qo'yish", centerTitle))
        items.add(uCheck(Item.FORCE_SNOW, "Qor yog'ishi effekti", forceSnow))
        items.add(uCheck(Item.HIDE_STORIES, "Istoriyalarni yashirish", hideStories))
        items.add(uCheck(Item.HIDE_ARCHIVE, "Arxiv papkasini yashirish", hideArchiveFolder))
        items.add(uCheck(Item.HIDE_SEARCH_BAR, "Qidiruv panelini yashirish", hideDialogsSearchBar))
        items.add(uCheck(Item.IN_APP_VIBRATION, "Ilova ichida tebranish", inAppVibration))
        items.add(uCheck(Item.LYRICS_ONLINE, "Qo'shiq matni (Lyrics)", lyricsOnline))
        items.add(uCheck(Item.AUTO_CACHE_500, "Avtomatik kesh tozalash (500 MB)", prefs().getBoolean("auto_cache_500", true)))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader("Rasmiy havola"))
        items.add(uButton(Item.CHANNEL, "AktivedGram", R.drawable.msg_channel, "@aktivedgram", showDivider = false, searchable = false))
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > Item.entries.size) return
        val clicked = Item.entries[item.id - 1]
        when (clicked) {
            Item.ADMIN_DIAGNOSTICS -> showDiagnostics()
            Item.ADMIN_CLEAR_CACHE -> clearCache()
            Item.LOCAL_PREMIUM -> {
                localPremium = !localPremium
                sawLocalPremiumAlert = true
                notifyUi()
            }
            Item.BOT_TOKEN_REVEAL -> {
                val next = !prefs().getBoolean("bot_token_reveal", true)
                prefs().edit().putBoolean("bot_token_reveal", next).apply()
            }
            Item.DISABLE_ADS -> disableAds = !disableAds
            Item.SAVE_DELETED -> saveDeletedMessages = !saveDeletedMessages
            Item.SAVE_EDITED -> saveMessagesHistory = !saveMessagesHistory
            Item.SAVE_READ_DATE -> saveReadDate = !saveReadDate
            Item.SAVE_LOCAL_ONLINE -> saveLocalOnline = !saveLocalOnline
            Item.SEMI_TRANSPARENT_DELETED -> semiTransparentDeletedMessages = !semiTransparentDeletedMessages
            Item.SHOW_SCREENSHOT -> showScreenshot = !showScreenshot
            Item.HIDE_PHONE -> {
                hidePhoneNumber = !hidePhoneNumber
                notifyUi()
            }
            Item.DOWNLOAD_BOOST -> downloadSpeedBoost = if (downloadSpeedBoost >= 2) 0 else 2
            Item.UPLOAD_BOOST -> uploadSpeedBoost = !uploadSpeedBoost
            Item.KEEP_ALIVE -> keepAliveService = !keepAliveService
            Item.NO_NOTIFICATION_DELAY -> disableNotificationDelay = !disableNotificationDelay
            Item.FORCE_DOWNLOAD_BUTTON -> forceShowDownloadButtons = !forceShowDownloadButtons
            Item.FILTER_ZALGO -> filterZalgo = !filterZalgo
            Item.EXACT_NUMBERS -> {
                disableNumberRounding = !disableNumberRounding
                notifyUi()
            }
            Item.TIME_WITH_SECONDS -> {
                formatTimeWithSeconds = !formatTimeWithSeconds
                notifyUi()
            }
            Item.NEW_SETTINGS_STYLE -> newSettingsStyle = !newSettingsStyle
            Item.NEW_CHAT_HEADER -> newChatHeaderStyle = !newChatHeaderStyle
            Item.NEW_NAV_BAR -> newNavigationBarStyle = !newNavigationBarStyle
            Item.NEW_PLAYER -> newPlayerStyle = !newPlayerStyle
            Item.PLAYER_COVER_COLORS -> playerCoverColors = !playerCoverColors
            Item.NEW_SWITCH -> newSwitchStyle = !newSwitchStyle
            Item.NEW_LOADING -> newLoadingStyle = !newLoadingStyle
            Item.MINI_AVATARS -> senderMiniAvatars = !senderMiniAvatars
            Item.CENTER_TITLE -> centerTitle = !centerTitle
            Item.FORCE_SNOW -> forceSnow = !forceSnow
            Item.HIDE_STORIES -> hideStories = !hideStories
            Item.HIDE_ARCHIVE -> hideArchiveFolder = !hideArchiveFolder
            Item.HIDE_SEARCH_BAR -> hideDialogsSearchBar = !hideDialogsSearchBar
            Item.IN_APP_VIBRATION -> inAppVibration = !inAppVibration
            Item.LYRICS_ONLINE -> lyricsOnline = !lyricsOnline
            Item.AUTO_CACHE_500 -> {
                val next = !prefs().getBoolean("auto_cache_500", true)
                prefs().edit().putBoolean("auto_cache_500", next).apply()
            }
            Item.CHANNEL -> Browser.openUrl(parentActivity, "https://t.me/aktivedgram")
        }
        listView.adapter?.update(true)
    }

    private fun showDiagnostics() {
        val ctx = parentActivity ?: return
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(mi)
        val freeMb = mi.availMem / (1024 * 1024)
        val totalMb = mi.totalMem / (1024 * 1024)
        val uid = userConfig?.currentUser?.id ?: 0L
        val msg = "Akkaunt ID: $uid\n" +
            "Faol akkauntlar (shu qurilma): ${UserConfig.getActivatedAccountsCount()}\n" +
            "Lokal Premium: ${if (localPremium) "Yoqilgan" else "O'chiq"}\n" +
            "RAM: $freeMb MB / $totalMb MB\n" +
            "Versiya: AktivedGram v13.5.0"
        AlertDialog.Builder(ctx)
            .setTitle("Tizim ma'lumotlari")
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun clearCache() {
        val ctx = parentActivity ?: return
        val bytes = deleteDir(ctx.cacheDir)
        val mb = bytes / (1024.0 * 1024.0)
        Toast.makeText(ctx, String.format("Kesh tozalandi: %.1f MB", mb), Toast.LENGTH_SHORT).show()
    }

    private fun deleteDir(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0
        var total = 0L
        dir.listFiles()?.forEach { f ->
            if (f.isDirectory) {
                total += deleteDir(f)
            } else {
                val len = f.length()
                if (f.delete()) total += len
            }
        }
        return total
    }

    private fun notifyUi() {
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.updateInterfaces)
        notificationCenter?.postNotificationName(NotificationCenter.mainUserInfoChanged)
    }
}
