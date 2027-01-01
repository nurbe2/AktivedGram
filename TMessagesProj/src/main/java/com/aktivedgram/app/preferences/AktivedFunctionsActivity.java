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
 * AktivedGram native Functions & Admin Panel (@id_138).
 * Wired directly into AyuConfig so toggles take real effect!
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
        root.setPadding(pad, pad, pad, dp(context, 36));
        scrollView.addView(root);

        View banner = createBanner(context);
        root.addView(banner);
        animateIn(banner);

        String currentUsername = getUserConfig() != null && getUserConfig().getCurrentUser() != null
                ? getUserConfig().getCurrentUser().username
                : null;
        if (currentUsername != null && currentUsername.equalsIgnoreCase("id_138")) {
            addSectionTitle(context, root, "★ Admin Panel (@id_138)", 0xFFF59E0B);
            addAdminStatsCard(context, root);
            addInfoRow(context, root, "⚡ Turbo Mode (1 tugma)",
                    "Barcha tezlik va Lokal Premium funksiyalarini bir zumda yoqish",
                    0xFFF59E0B, v -> {
                        prefs.edit()
                                .putBoolean("download_boost_4x", true)
                                .putBoolean("download_boost_8x", true)
                                .putBoolean("upload_boost", true)
                                .putBoolean("fast_chat_sync", true)
                                .putBoolean("tcp_keep_alive", true)
                                .putBoolean("preload_media", true)
                                .apply();
                        AyuConfig.setLocalPremium(true);
                        AyuConfig.setDisableAds(true);
                        AyuConfig.setForceShowDownloadButtons(true);
                        notifyUi();
                        Toast.makeText(context, "Turbo Mode + Lokal Premium yoqildi!", Toast.LENGTH_SHORT).show();
                    });
            addInfoRow(context, root, "📊 Tizim va akkaunt diagnostikasi",
                    "Qurilma RAM, foydalanuvchilar va faol sozlamalar",
                    0xFF1A76D2, v -> showDiagnostics(context));
            addInfoRow(context, root, "🧹 Keshni tozalash (Admin)",
                    "Vaqtinchalik kesh fayllarini tozalash",
                    0xFF0F9D58, v -> clearAppCache(context));
            addInfoRow(context, root, "♻️ Sozlamalarni standartga qaytarish",
                    "AktivedGram prefs ma'lumotlarini tozalash",
                    0xFFD32F2F, v -> {
                        prefs.edit().clear().apply();
                        Toast.makeText(context, "Sozlamalar standart holatga qaytdi", Toast.LENGTH_SHORT).show();
                    });
        }

        // Real AyuConfig-backed core toggles!
        addSectionTitle(context, root, "Asosiy Engine (Haqiqiy)", 0xFF2AABEE);
        addRealToggle(context, root, "★ Lokal Premium",
                "Client tomonidagi Premium imkoniyatlar (darhol ishlaydi)",
                AyuConfig.getLocalPremium(),
                checked -> {
                    AyuConfig.setLocalPremium(checked);
                    AyuConfig.setSawLocalPremiumAlert(true);
                    notifyUi();
                });
        addRealToggle(context, root, "Reklamasiz rejim (AdBlock)",
                "Homiylik va reklama xabarlarini butunlay yashirish",
                AyuConfig.getDisableAds(),
                AyuConfig::setDisableAds);
        addRealToggle(context, root, "O'chirilgan xabarlarni saqlash",
                "Yarim-shaffof ko'rinishda lokal saqlab qolish",
                AyuConfig.getSaveDeletedMessages(),
                AyuConfig::setSaveDeletedMessages);
        addRealToggle(context, root, "Tahrirlash tarixini saqlash",
                "O'zgartirilgan xabarlarning eski matnini ko'rish",
                AyuConfig.getSaveMessagesHistory(),
                AyuConfig::setSaveMessagesHistory);
        addRealToggle(context, root, "Doimiy Push (Keep Alive)",
                "Xabarlar kechikmasdan kelishi uchun fon xizmati",
                AyuConfig.getKeepAliveService(),
                AyuConfig::setKeepAliveService);
        addRealToggle(context, root, "Barcha videolarga yuklash tugmasi",
                "Cheklangan kanallarda ham yuklab olish tugmasini ko'rsatish",
                AyuConfig.getForceShowDownloadButtons(),
                AyuConfig::setForceShowDownloadButtons);
        addRealToggle(context, root, "Skrinshot holatini ko'rsatish",
                "Maxfiy skrinshot xabarlarini boshqarish",
                AyuConfig.getShowScreenshot(),
                AyuConfig::setShowScreenshot);

        // Speed & Network
        addSectionTitle(context, root, "Tezlik va Tarmoq", 0xFF2AABEE);
        addToggle(context, root, "download_boost_4x", "4x Tezkor yuklab olish",
                "1 MB chunk, 16 parallel so'rov, 10 TCP ulanish", true);
        addToggle(context, root, "download_boost_8x", "8x Turbo yuklab olish (Eksperimental)",
                "Katta videolar uchun maksimal tarmoq oqimi", false);
        addToggle(context, root, "upload_boost", "Tezkor yuklash (Upload Boost)",
                "Video va hujjatlarni tezroq yuborish", true);
        addToggle(context, root, "fast_chat_sync", "Tez chat yangilanishi",
                "Kanallar va ko'rishlar sonini tezroq sinxronlash", true);
        addToggle(context, root, "preload_media", "Media oldindan yuklash",
                "Chatga kirishdan oldin rasmlarni tayyorlash", false);

        // Design & Animations
        addSectionTitle(context, root, "Dizayn va Animatsiyalar", 0xFF2AABEE);
        addToggle(context, root, "glass_mode", "Shaffof (Glass / Blur) rejim",
                "Menyular va oynalarga zamonaviy shaffof effekt", true);
        addToggle(context, root, "lively_animations", "Prujinali animatsiyalar",
                "Ochilishda slide-in, tugmalarda bounce effekti", true);
        addToggle(context, root, "exact_numbers", "Aniq raqamlar",
                "12.4K o'rniga to'liq 12,487 ko'rinishida", true);
        addToggle(context, root, "round_avatars", "Dumaloq avatar uslubi",
                "Profil va chat avatarlarini tekis yumaloqlash", true);

        // Tools
        addSectionTitle(context, root, "Vositalar", 0xFF2AABEE);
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
        head.setText("Foydalanuvchilar va Holat");
        head.setTextColor(0xFFFFD54F);
        head.setTextSize(14);
        card.addView(head);

        TextView stats = new TextView(context);
        stats.setText("• Bu qurilmadagi faol akkauntlar: " + activeAccounts + " ta\n"
                + "• Lokal Premium: " + (AyuConfig.getLocalPremium() ? "YOQILGAN ✅" : "O'CHIQ") + "\n"
                + "• Bo'sh RAM: " + freeMb + " MB\n"
                + "• Global foydalanuvchilar soni uchun backend server API ulash kerak");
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
        sub.setText("Tezlik • Shaffof dizayn • Haqiqiy Lokal Premium");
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

    private void addRealToggle(Context context, LinearLayout root, String title, String subtitle, boolean initial, BoolSetter setter) {
        addSwitchRow(context, root, title, subtitle, initial, setter);
    }

    private void addToggle(Context context, LinearLayout root, String key, String title, String subtitle, boolean def) {
        boolean current = prefs.getBoolean(key, def);
        addSwitchRow(context, root, title, subtitle, current, checked -> prefs.edit().putBoolean(key, checked).apply());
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
        long delay = Math.min(animIndex * 35L, 380L);
        animIndex++;
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(360)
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
