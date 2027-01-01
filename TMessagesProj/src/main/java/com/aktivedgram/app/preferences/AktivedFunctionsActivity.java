package com.aktivedgram.app.preferences;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/**
 * AktivedGram custom native Settings/Functions screen (from-source build).
 * Replaces pointing to exteraGram's AppearancePreferencesActivity.
 */
public class AktivedFunctionsActivity extends BaseFragment {

    private static final String PREFS_NAME = "aktivedgram_prefs";

    private SharedPreferences prefs;

    @Override
    public View createView(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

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
        root.setPadding(pad, pad, pad, dp(context, 28));
        scrollView.addView(root);

        // Header Banner
        root.addView(createBanner(context));

        // Section: Speed & Network
        addSectionTitle(context, root, "Tezlik va Tarmoq");
        addToggle(context, root, "download_boost_4x", "4x+ Tezkor yuklab olish",
                "1 MB chunk, 16 parallel so'rov, 10 TCP ulanish, 24 MB byudjet", true);
        addToggle(context, root, "upload_boost", "Tezkor yuklash (Upload Boost)",
                "Video va fayllarni maksimal tezlikda yuborish", true);
        addToggle(context, root, "fast_chat_sync", "Tez chat yangilanishi",
                "Kanallar va ko'rishlar sonini tezroq yangilash", true);

        // Section: Visual & Animations
        addSectionTitle(context, root, "Dizayn va Animatsiyalar");
        addToggle(context, root, "glass_mode", "Shaffof (Glass / Blur) rejim",
                "Menyular va oynalarga zamonaviy shaffof effekt", true);
        addToggle(context, root, "lively_animations", "Qimirlovchi animatsiyalar",
                "Prujinali o'tishlar, 3D menyu, avatar va pleyer effektlari", true);
        addToggle(context, root, "exact_numbers", "Aniq raqamlar",
                "12.4K o'rniga to'liq 12,487 ko'rinishida", true);

        // Section: Privacy & History
        addSectionTitle(context, root, "Maxfiylik va Tarix");
        addToggle(context, root, "local_premium", "Lokal Premium",
                "Mijoz (client) tomonidagi Premium imkoniyatlar", true);
        addToggle(context, root, "ad_block", "Reklamasiz rejim (AdBlock)",
                "Homiylik va reklama xabarlarini yashirish", true);
        addToggle(context, root, "save_deleted", "O'chirilgan xabarlarni saqlash",
                "Yarim-shaffof ko'rinishda lokal saqlab qolish", true);
        addToggle(context, root, "save_edited", "Tahrirlash tarixini saqlash",
                "O'zgartirilgan xabarlarning eski matnini ko'rish", true);
        addToggle(context, root, "hide_phone", "Telefon raqamni yashirish",
                "Sozlamalar va menyuda skrinshot uchun xavfsiz", true);

        // Optional @id_138 Admin info card
        String currentUsername = getUserConfig() != null && getUserConfig().getCurrentUser() != null
                ? getUserConfig().getCurrentUser().username
                : null;
        if (currentUsername != null && currentUsername.equalsIgnoreCase("id_138")) {
            addSectionTitle(context, root, "Admin Panel (@id_138)");
            addInfoRow(context, root, "VIP Status", "Faol — AktivedGram @id_138", v ->
                    Toast.makeText(context, "AktivedGram @id_138 VIP rejim faol!", Toast.LENGTH_SHORT).show());
        }

        // Section: Links
        addSectionTitle(context, root, "Rasmiy havola");
        addInfoRow(context, root, "@aktivedgram kanali", "Yangiliklar va yangilanishlar (https://t.me/aktivedgram)", v ->
                Browser.openUrl(context, "https://t.me/aktivedgram"));

        fragmentView = scrollView;
        return fragmentView;
    }

    private View createBanner(Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = dp(context, 18);
        box.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF2AABEE, 0xFF1A76D2}
        );
        bg.setCornerRadius(dp(context, 16));
        box.setBackground(bg);

        TextView title = new TextView(context);
        title.setText("AktivedGram Functions");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(20);
        box.addView(title);

        TextView sub = new TextView(context);
        sub.setText("Tezlik • Shaffof dizayn • Lokal Premium");
        sub.setTextColor(0xFFE3F2FD);
        sub.setTextSize(13);
        sub.setPadding(0, dp(context, 6), 0, 0);
        box.addView(sub);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 12);
        box.setLayoutParams(lp);
        return box;
    }

    private void addSectionTitle(Context context, LinearLayout root, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextColor(0xFF2AABEE);
        tv.setTextSize(13);
        tv.setPadding(dp(context, 6), dp(context, 14), dp(context, 6), dp(context, 6));
        root.addView(tv);
    }

    private void addToggle(Context context, LinearLayout root, String key, String title, String subtitle, boolean def) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p = dp(context, 14);
        row.setPadding(p, dp(context, 12), p, dp(context, 12));

        GradientDrawable card = new GradientDrawable();
        card.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        card.setCornerRadius(dp(context, 12));
        row.setBackground(card);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textCol.setLayoutParams(textLp);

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
        boolean current = prefs.getBoolean(key, def);
        sw.setChecked(current);
        sw.setOnCheckedChangeListener((btn, isChecked) -> prefs.edit().putBoolean(key, isChecked).apply());

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = dp(context, 8);
        root.addView(row, lp);
    }

    private void addInfoRow(Context context, LinearLayout root, String title, String subtitle, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        int p = dp(context, 14);
        row.setPadding(p, dp(context, 12), p, dp(context, 12));

        GradientDrawable card = new GradientDrawable();
        card.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        card.setCornerRadius(dp(context, 12));
        row.setBackground(card);

        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(0xFF2AABEE);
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
    }

    private int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
