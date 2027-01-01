package com.aktivedgram.app.preferences;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.exteragram.messenger.ExteraConfig;
import com.radolyn.ayugram.AyuConfig;

import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.util.Map;

/**
 * AktivedGram Pro Functions & Admin Panel (@id_138).
 * Directly wired to real AyuConfig & ExteraConfig engines!
 */
public class AktivedFunctionsActivity extends BaseFragment {

    private static final String PREFS_NAME = "aktivedgram_prefs";
    private SharedPreferences prefs;
    private int animIndex = 0;

    @Override
    public View createView(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        animIndex = 0;

        actionBar.setBackButtonImage(android.R.drawable.ic_menu_revert);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("Aktived Functions");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        ScrollView scrollView = new ScrollView(context);
        scrollView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 14);
        root.setPadding(pad, pad, pad, dp(context, 40));
        scrollView.addView(root);

        View banner = createBanner(context);
        root.addView(banner);
        animateIn(banner);

        // Admin Panel (@id_138)
        String currentUsername = getUserConfig() != null && getUserConfig().getCurrentUser() != null
                ? getUserConfig().getCurrentUser().username
                : null;
        if (currentUsername != null && currentUsername.equalsIgnoreCase("id_138")) {
            addSectionTitle(context, root, "★ Admin Panel (@id_138)", 0xFFF59E0B);
            addAdminStatsCard(context, root);
            addInfoRow(context, root, "⚡ ULTRA TURBO MODE (1 tugma)",
                    "Lokal Premium + AdBlock + Ultra Download/Upload + Yangi dizayn + Aniq raqamlar",
                    0xFFF59E0B, v -> {
                        AyuConfig.setLocalPremium(true);
                        AyuConfig.setSawLocalPremiumAlert(true);
                        AyuConfig.setDisableAds(true);
                        AyuConfig.setSaveDeletedMessages(true);
                        AyuConfig.setSaveMessagesHistory(true);
                        AyuConfig.setForceShowDownloadButtons(true);
                        ExteraConfig.setDownloadSpeedBoost(2);
                        ExteraConfig.setUploadSpeedBoost(true);
                        ExteraConfig.setDisableNotificationDelay(true);
                        ExteraConfig.setDisableNumberRounding(true);
                        ExteraConfig.setNewSettingsStyle(true);
                        ExteraConfig.setNewChatHeaderStyle(true);
                        ExteraConfig.setNewPlayerStyle(true);
                        ExteraConfig.setNewLoadingStyle(true);
                        ExteraConfig.setNewSwitchStyle(true);
                        notifyUi();
                        Toast.makeText(context, "⚡ ULTRA TURBO MODE yoqildi!", Toast.LENGTH_SHORT).show();
                    });
            addInfoRow(context, root, "📊 Tizim va akkaunt diagnostikasi",
                    "RAM, Android, faol akkauntlar, Premium va tezlik holati",
                    0xFF1A76D2, v -> showDiagnostics(context));
            addInfoRow(context, root, "🧹 Keshni tozalash (Admin)",
                    "Vaqtinchalik kesh fayllarini tozalash",
                    0xFF0F9D58, v -> clearAppCache(context));
            addInfoRow(context, root, "♻️ Aktived sozlamalarini tiklash",
                    "Barcha Aktived prefs ma'lumotlarini tozalash",
                    0xFFD32F2F, v -> {
                        prefs.edit().clear().apply();
                        Toast.makeText(context, "Sozlamalar standart holatga qaytdi", Toast.LENGTH_SHORT).show();
                    });
        }

        // Section 1: Core Engine (AyuConfig)
        addSectionTitle(context, root, "★ Asosiy Engine (Haqiqiy)", 0xFF2AABEE);
        addSwitchRow(context, root, "Lokal Premium",
                "Client tomonidagi Premium imkoniyatlar (darhol ishlaydi)",
                AyuConfig.getLocalPremium(), c -> {
                    AyuConfig.setLocalPremium(c);
                    AyuConfig.setSawLocalPremiumAlert(true);
                    notifyUi();
                });
        addSwitchRow(context, root, "Reklamasiz rejim (AdBlock)",
                "Homiylik va reklama xabarlarini butunlay yashirish",
                AyuConfig.getDisableAds(), AyuConfig::setDisableAds);
        addSwitchRow(context, root, "O'chirilgan xabarlarni saqlash",
                "Yarim-shaffof ko'rinishda lokal saqlab qolish",
                AyuConfig.getSaveDeletedMessages(), AyuConfig::setSaveDeletedMessages);
        addSwitchRow(context, root, "Tahrirlash tarixini saqlash",
                "O'zgartirilgan xabarlarning eski matnini ko'rish",
                AyuConfig.getSaveMessagesHistory(), AyuConfig::setSaveMessagesHistory);
        addSwitchRow(context, root, "O'qilgan sanani saqlash",
                "Xabar qachon o'qilganini mahalliy eslab qolish",
                AyuConfig.getSaveReadDate(), AyuConfig::setSaveReadDate);
        addSwitchRow(context, root, "Oxirgi kirishni lokal saqlash",
                "Yashirilgan online vaqtlarni lokal qayd etish",
                AyuConfig.getSaveLocalOnline(), AyuConfig::setSaveLocalOnline);
        addSwitchRow(context, root, "Yarim-shaffof o'chirilgan xabarlar",
                "O'chirilgan xabarlarni ajratib ko'rsatish",
                AyuConfig.getSemiTransparentDeletedMessages(), AyuConfig::setSemiTransparentDeletedMessages);
        addSwitchRow(context, root, "Doimiy Push (Keep Alive)",
                "Xabarlar kechikmasdan kelishi uchun fon xizmati",
                AyuConfig.getKeepAliveService(), AyuConfig::setKeepAliveService);
        addSwitchRow(context, root, "Barcha videolarga yuklash tugmasi",
                "Cheklangan kanallarda ham yuklab olish tugmasini chiqarish",
                AyuConfig.getForceShowDownloadButtons(), AyuConfig::setForceShowDownloadButtons);
        addSwitchRow(context, root, "Skrinshot holatini ko'rsatish",
                "Maxfiy skrinshot xabarlarini boshqarish",
                AyuConfig.getShowScreenshot(), AyuConfig::setShowScreenshot);
        addSwitchRow(context, root, "Ghost holatini ko'rsatish",
                "Sarlavhada Arvoh rejimi belgisini ko'rsatish",
                AyuConfig.getDisplayGhostStatus(), AyuConfig::setDisplayGhostStatus);

        // Section 2: Speed & Network (ExteraConfig)
        addSectionTitle(context, root, "⚡ Tezlik va Tarmoq (Haqiqiy)", 0xFF00B4D8);
        addSwitchRow(context, root, "Ultra Yuklab olish (4x+)",
                "Katta video va fayllarni maksimal tezlikda yuklab olish",
                ExteraConfig.getDownloadSpeedBoost() >= 2,
                c -> ExteraConfig.setDownloadSpeedBoost(c ? 2 : 0));
        addSwitchRow(context, root, "Tezkor yuklash (Upload Boost)",
                "Video va hujjatlarni yuqori tezlikda yuborish",
                ExteraConfig.getUploadSpeedBoost(), ExteraConfig::setUploadSpeedBoost);
        addSwitchRow(context, root, "Bildirishnoma kechikishini o'chirish",
                "Xabarlar kelishi bilanoq darhol push chiqarish",
                ExteraConfig.getDisableNotificationDelay(), ExteraConfig::setDisableNotificationDelay);
        addSwitchRow(context, root, "Zalgo matn filtri",
                "Buzuq/qotiradigan belgili xabarlarni avtomatik tozalash",
                ExteraConfig.getFilterZalgo(), ExteraConfig::setFilterZalgo);

        // Section 3: Design & Modern UI (ExteraConfig)
        addSectionTitle(context, root, "🎨 Dizayn va Zamonaviy Uslub", 0xFF8B5CF6);
        addSwitchRow(context, root, "Aniq raqamlar (12,487)",
                "12.4K o'rniga to'liq sonlarni ko'rsatish",
                ExteraConfig.getDisableNumberRounding(), c -> {
                    ExteraConfig.setDisableNumberRounding(c);
                    notifyUi();
                });
        addSwitchRow(context, root, "Vaqtni soniya bilan ko'rsatish",
                "Xabar vaqtida HH:MM:SS formatini yoqish",
                ExteraConfig.getFormatTimeWithSeconds(), c -> {
                    ExteraConfig.setFormatTimeWithSeconds(c);
                    notifyUi();
                });
        addSwitchRow(context, root, "Yangi Sozlamalar dizayni",
                "Zamonaviy karta va ikonli sozlamalar ko'rinishi",
                ExteraConfig.getNewSettingsStyle(), ExteraConfig::setNewSettingsStyle);
        addSwitchRow(context, root, "Yangi Chat sarlavhasi dizayni",
                "Chiroyli zamonaviy chat header uslubi",
                ExteraConfig.getNewChatHeaderStyle(), ExteraConfig::setNewChatHeaderStyle);
        addSwitchRow(context, root, "Yangi Pastki navigatsiya paneli",
                "Yangilangan tab va pastki menyu dizayni",
                ExteraConfig.getNewNavigationBarStyle(), ExteraConfig::setNewNavigationBarStyle);
        addSwitchRow(context, root, "Yangi Pleyer dizayni",
                "Musiqa va ovozli xabarlar uchun zamonaviy pleyer",
                ExteraConfig.getNewPlayerStyle(), ExteraConfig::setNewPlayerStyle);
        addSwitchRow(context, root, "Pleyerda albom rangi",
                "Musiqa muqovasiga mos rangli fon",
                ExteraConfig.getPlayerCoverColors(), ExteraConfig::setPlayerCoverColors);
        addSwitchRow(context, root, "Yangi Switch (Tugma) uslubi",
                "Silliq zamonaviy yoqish/o'chirish tugmalari",
                ExteraConfig.getNewSwitchStyle(), ExteraConfig::setNewSwitchStyle);
        addSwitchRow(context, root, "Yangi Loading animatsiyasi",
                "Silliqroq va chiroyliroq yuklanish effekti",
                ExteraConfig.getNewLoadingStyle(), ExteraConfig::setNewLoadingStyle);
        addSwitchRow(context, root, "Qor yog'ishi effekti (Snow)",
                "Chat fonida chiroyli qor animatsiyasi",
                ExteraConfig.getForceSnow(), ExteraConfig::setForceSnow);
        addSwitchRow(context, root, "Xabar yonida mini-avatarlar",
                "Guruhlarda jo'natuvchi rasmini ko'rsatish",
                ExteraConfig.getSenderMiniAvatars(), ExteraConfig::setSenderMiniAvatars);
        addSwitchRow(context, root, "Sarlavhani markazga qo'yish",
                "Yuqori paneldagi yozuvni o'rtaga joylash",
                ExteraConfig.getCenterTitle(), ExteraConfig::setCenterTitle);

        // Section 4: Privacy & Comfort (ExteraConfig)
        addSectionTitle(context, root, "🛡 Maxfiylik va Qulaylik", 0xFF10B981);
        addSwitchRow(context, root, "Telefon raqamni yashirish",
                "Sozlamalar va menyuda skrinshot uchun xavfsiz",
                ExteraConfig.getHidePhoneNumber(), c -> {
                    ExteraConfig.setHidePhoneNumber(c);
                    notifyUi();
                });
        addSwitchRow(context, root, "Istoriyalarni (Stories) yashirish",
                "Chatlar ro'yxati tepasidagi istoriyalarni olib tashlash",
                ExteraConfig.getHideStories(), ExteraConfig::setHideStories);
        addSwitchRow(context, root, "Arxiv papkasini yashirish",
                "Chatlar ro'yxatini toza saqlash",
                ExteraConfig.getHideArchiveFolder(), ExteraConfig::setHideArchiveFolder);
        addSwitchRow(context, root, "Qidiruv qatorini yashirish",
                "Chatlar ro'yxatidagi ortiqcha qidiruv panelini yashirish",
                ExteraConfig.getHideDialogsSearchBar(), ExteraConfig::setHideDialogsSearchBar);
        addSwitchRow(context, root, "Ilova ichida tebranish (Vibration)",
                "Tugma bosganda haptic javob berish",
                ExteraConfig.getInAppVibration(), ExteraConfig::setInAppVibration);
        addSwitchRow(context, root, "Qo'shiq matni (Lyrics Online)",
                "Musiqa tinglayotganda matnini internetdan topish",
                ExteraConfig.getLyricsOnline(), ExteraConfig::setLyricsOnline);

        // Section 5: Tools
        addSectionTitle(context, root, "🧰 Vositalar", 0xFF2AABEE);
        addInfoRow(context, root, "Keshni tozalash",
                "Keraksiz vaqtinchalik fayllarni o'chirish",
                0xFF0F9D58, v -> clearAppCache(context));
        addInfoRow(context, root, "@aktivedgram kanali",
                "Yangiliklar va yangilanishlar (t.me/aktivedgram)",
                0xFF2AABEE, v -> Browser.openUrl(context, "https://t.me/aktivedgram"));

        fragmentView = scrollView;
        return fragmentView;
    }

    private void addAdminStatsCard(Context context, LinearLayout root) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(context, 14);
        card.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF1E293B, 0xFF0F172A}
        );
        bg.setCornerRadius(dp(context, 14));
        bg.setStroke(dp(context, 1), 0xFFF59E0B);
        card.setBackground(bg);

        int activeAccounts = UserConfig.getActivatedAccountsCount();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        long freeMb = mi.availMem / (1024 * 1024);

        TextView head = new TextView(context);
        head.setText("Foydalanuvchilar va Engine Holati");
        head.setTextColor(0xFFFFD54F);
        head.setTextSize(14);
        card.addView(head);

        TextView stats = new TextView(context);
        stats.setText("• Bu qurilmadagi akkauntlar: " + activeAccounts + " ta\n"
                + "• Lokal Premium: " + (AyuConfig.getLocalPremium() ? "YOQILGAN ✅" : "O'CHIQ") + "\n"
                + "• Download Boost: " + (ExteraConfig.getDownloadSpeedBoost() >= 2 ? "ULTRA 4x+ ⚡" : "Oddiy") + "\n"
                + "• Bo'sh RAM: " + freeMb + " MB");
        stats.setTextColor(0xFFE2E8F0);
        stats.setTextSize(12);
        stats.setPadding(0, dp(context, 6), 0, 0);
        card.addView(stats);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 10);
        root.addView(card, lp);
        attachBounce(card);
        animateIn(card);
    }

    private void notifyUi() {
        try {
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.updateInterfaces);
            if (getNotificationCenter() != null) {
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
            }
        } catch (Exception ignored) {
        }
    }

    private void showDiagnostics(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        long freeMb = mi.availMem / (1024 * 1024);
        long totalMb = mi.totalMem / (1024 * 1024);
        long uid = (getUserConfig() != null && getUserConfig().getCurrentUser() != null)
                ? getUserConfig().getCurrentUser().id : 0;
        String uname = (getUserConfig() != null && getUserConfig().getCurrentUser() != null && getUserConfig().getCurrentUser().username != null)
                ? "@" + getUserConfig().getCurrentUser().username : "-";
        int enabledCount = 0;
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (Boolean.TRUE.equals(e.getValue())) enabledCount++;
        }

        String msg = "Akkaunt: " + uname + " (ID: " + uid + ")\n"
                + "Bu qurilmadagi akkauntlar: " + UserConfig.getActivatedAccountsCount() + " ta\n"
                + "Lokal Premium: " + (AyuConfig.getLocalPremium() ? "YOQILGAN" : "O'CHIQ") + "\n"
                + "Download Boost: " + ExteraConfig.getDownloadSpeedBoost() + "\n"
                + "Versiya: AktivedGram v13.5.0\n"
                + "Paket: com.aktivedgram.app\n"
                + "Android: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n"
                + "Qurilma: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "RAM (bo'sh / jami): " + freeMb + " MB / " + totalMb + " MB\n"
                + "Faol Aktived prefs: " + enabledCount + " ta";

        new AlertDialog.Builder(context)
                .setTitle("AktivedGram Diagnostika")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    private void clearAppCache(Context context) {
        long deleted = deleteDir(context.getCacheDir());
        double mb = deleted / (1024.0 * 1024.0);
        Toast.makeText(context, String.format("Kesh tozalandi: %.1f MB", mb), Toast.LENGTH_SHORT).show();
    }

    private long deleteDir(File dir) {
        if (dir == null || !dir.exists()) return 0;
        long bytes = 0;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) bytes += deleteDir(f);
                else {
                    long len = f.length();
                    if (f.delete()) bytes += len;
                }
            }
        }
        return bytes;
    }

    private View createBanner(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = dp(context, 18);
        box.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF0D47A1, 0xFF1976D2, 0xFF2AABEE}
        );
        bg.setCornerRadius(dp(context, 18));
        box.setBackground(bg);

        ImageView logo = new ImageView(context);
        logo.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(dp(context, 64), dp(context, 64));
        imgLp.bottomMargin = dp(context, 8);
        box.addView(logo, imgLp);

        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                logo,
                PropertyValuesHolder.ofFloat("scaleX", 1f, 1.08f),
                PropertyValuesHolder.ofFloat("scaleY", 1f, 1.08f)
        );
        pulse.setDuration(1500);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();

        TextView title = new TextView(context);
        title.setText("AktivedGram Functions");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20);
        box.addView(title);

        TextView sub = new TextView(context);
        sub.setText("30+ Haqiqiy Funksiya • Tezlik • Dizayn • Admin");
        sub.setTextColor(0xFFE3F2FD);
        sub.setTextSize(12);
        sub.setPadding(0, dp(context, 4), 0, 0);
        box.addView(sub);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 12);
        box.setLayoutParams(lp);
        return box;
    }

    private void addSectionTitle(Context context, LinearLayout root, String text, int color) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(13);
        tv.setPadding(dp(context, 6), dp(context, 14), dp(context, 6), dp(context, 6));
        root.addView(tv);
        animateIn(tv);
    }

    private interface BoolSetter {
        void set(boolean value);
    }

    private void addSwitchRow(Context context, LinearLayout root, String title, String subtitle, boolean initial, BoolSetter setter) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p = dp(context, 14);
        row.setPadding(p, dp(context, 12), p, dp(context, 12));

        GradientDrawable card = new GradientDrawable();
        card.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        card.setCornerRadius(dp(context, 14));
        row.setBackground(card);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        tvTitle.setTextSize(15);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(context);
        tvSub.setText(subtitle);
        tvSub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        tvSub.setTextSize(12);
        textCol.addView(tvSub);

        Switch sw = new Switch(context);
        sw.setChecked(initial);
        sw.setOnCheckedChangeListener((btn, isChecked) -> setter.set(isChecked));

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 8);
        root.addView(row, lp);
        attachBounce(row);
        animateIn(row);
    }

    private void addInfoRow(Context context, LinearLayout root, String title, String subtitle, int titleColor, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        int p = dp(context, 14);
        row.setPadding(p, dp(context, 12), p, dp(context, 12));

        GradientDrawable card = new GradientDrawable();
        card.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        card.setCornerRadius(dp(context, 14));
        row.setBackground(card);

        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(titleColor);
        tvTitle.setTextSize(15);
        row.addView(tvTitle);

        TextView tvSub = new TextView(context);
        tvSub.setText(subtitle);
        tvSub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        tvSub.setTextSize(12);
        row.addView(tvSub);

        row.setOnClickListener(onClick);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 8);
        root.addView(row, lp);
        attachBounce(row);
        animateIn(row);
    }

    private void animateIn(View v) {
        v.setAlpha(0f);
        v.setTranslationY(dp(v.getContext(), 16));
        long delay = Math.min(animIndex * 28L, 420L);
        animIndex++;
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(340)
                .setInterpolator(new OvershootInterpolator(1.05f))
                .start();
    }

    private void attachBounce(View v) {
        v.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(180)
                        .setInterpolator(new OvershootInterpolator(1.4f)).start();
            }
            return false;
        });
    }

    private int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
