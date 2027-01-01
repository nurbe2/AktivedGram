package com.aktivedgram.app.preferences;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.exteragram.messenger.ExteraConfig;
import com.radolyn.ayugram.AyuConfig;

import org.json.JSONObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AktivedGram Pro — Adaptive Light/Dark Theme + Admin Panel + Smart Tools.
 */
public class AktivedFunctionsActivity extends BaseFragment {

    private static final String PREFS_NAME = "aktivedgram_prefs";
    private static final String APP_VERSION = "13.5.0";
    private static final String QUICK_REPLIES_KEY = "quick_replies_list";
    private static final String NOTES_KEY = "mini_notes_text";
    private static final String AUTO_CACHE_LIMIT_MB_KEY = "auto_cache_limit_mb";
    private static final String UPDATE_API_URL = "https://api.github.com/repos/nurbe2/AktivedGram/releases/latest";

    private SharedPreferences prefs;
    private int animIndex = 0;

    // Adaptive palette (follows Telegram Light/Dark mode)
    private boolean isDark;
    private int bgColor;
    private int barColor;
    private int barFgColor;
    private int cardColor;
    private int cardStrokeColor;
    private int titleColorPrimary;
    private int subtitleColor;

    @Override
    public View createView(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        animIndex = 0;

        isDark = Theme.isCurrentThemeDark();
        bgColor = isDark ? 0xFF0B1220 : 0xFFF4F7FB;
        barColor = isDark ? 0xFF0F172A : 0xFFFFFFFF;
        barFgColor = isDark ? 0xFFFFFFFF : 0xFF0F172A;
        cardColor = isDark ? 0xFF131F37 : 0xFFFFFFFF;
        cardStrokeColor = isDark ? 0xFF1E3A5F : 0xFFE2E8F0;
        titleColorPrimary = isDark ? 0xFFF8FAFC : 0xFF0F172A;
        subtitleColor = isDark ? 0xFF94A3B8 : 0xFF64748B;

        maybeAutoCleanCache(context);

        Drawable backIcon = context.getResources().getDrawable(R.drawable.ic_ab_back).mutate();
        backIcon.setColorFilter(barFgColor, PorterDuff.Mode.SRC_IN);
        actionBar.setBackButtonDrawable(backIcon);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setBackgroundColor(barColor);
        actionBar.setTitleColor(barFgColor);
        actionBar.setItemsColor(barFgColor, false);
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
        scrollView.setBackgroundColor(bgColor);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 14);
        root.setPadding(pad, pad, pad, dp(context, 44));
        scrollView.addView(root);

        View banner = createBanner(context);
        root.addView(banner);
        animateIn(banner);

        // Admin Panel (@id_138)
        String currentUsername = getUserConfig() != null && getUserConfig().getCurrentUser() != null
                ? getUserConfig().getCurrentUser().username
                : null;
        if (currentUsername != null && currentUsername.equalsIgnoreCase("id_138")) {
            addSectionTitle(context, root, "★ ADMIN PANEL (@id_138)", isDark ? 0xFFFBBF24 : 0xFFD97706);
            addAdminStatsCard(context, root);
            addInfoRow(context, root, "⚡ ULTRA TURBO MODE (1 tugma)",
                    "Lokal Premium + AdBlock + Ultra Download/Upload + Yangi dizayn",
                    isDark ? 0xFFFBBF24 : 0xFFD97706, v -> {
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
            addInfoRow(context, root, "📊 Tizim va Foydalanuvchilar diagnostikasi",
                    "RAM, xotira, Android, akkauntlar va Premium holati",
                    isDark ? 0xFF38BDF8 : 0xFF0284C7, v -> showDiagnostics(context));
            addInfoRow(context, root, "♻️ Aktived sozlamalarini tiklash",
                    "Barcha Aktived prefs ma'lumotlarini tozalash",
                    isDark ? 0xFFF87171 : 0xFFDC2626, v -> {
                        prefs.edit().clear().apply();
                        Toast.makeText(context, "Sozlamalar standart holatga qaytdi", Toast.LENGTH_SHORT).show();
                    });
        }

        // NEW: Smart Tools added!
        addSectionTitle(context, root, "🧠 Aqlli Vositalar (Yangi)", isDark ? 0xFF38BDF8 : 0xFF0284C7);
        addInfoRow(context, root, "✨ Matn bezagi (Stylizer)",
                "Matnni chiroyli shrift va ramka bilan bezab nusxalash",
                isDark ? 0xFF38BDF8 : 0xFF0284C7, v -> showTextStylizerDialog(context));
        addInfoRow(context, root, "🔐 Parol generator",
                "8 / 12 / 16 / 24 belgili kuchli parol yaratish",
                isDark ? 0xFF34D399 : 0xFF059669, v -> showPasswordGenDialog(context));
        addInfoRow(context, root, "🎯 Chat / Username tez ochish",
                "@username yoki havolani kiritib darhol ochish",
                isDark ? 0xFFA78BFA : 0xFF7C3AED, v -> showQuickOpenDialog(context));
        addInfoRow(context, root, "📌 Shaxsiy Qaydlar (Mini Notes)",
                "Tezkor yozuvlarni ilova ichida saqlash",
                isDark ? 0xFFFBBF24 : 0xFFD97706, v -> showNotesDialog(context));
        addInfoRow(context, root, "📱 Qurilma va Xotira holati",
                "Bo'sh RAM, ichki xotira (GB) va kesh hajmi",
                isDark ? 0xFF60A5FA : 0xFF2563EB, v -> showDiagnostics(context));
        addInfoRow(context, root, "💬 Tez javoblar / Shablonlar",
                "Tayyor matnlarni 1 tugma bilan nusxalash va qo'shish",
                isDark ? 0xFF38BDF8 : 0xFF0284C7, v -> showQuickRepliesDialog(context));
        int curLimit = prefs.getInt(AUTO_CACHE_LIMIT_MB_KEY, 500);
        addInfoRow(context, root, "🧹 Avtomatik kesh nazorati",
                "Limit: " + (curLimit <= 0 ? "O'chiq" : curLimit + " MB") + " (bosib o'zgartiring)",
                isDark ? 0xFF34D399 : 0xFF059669, v -> showAutoCacheDialog(context));
        addInfoRow(context, root, "🧹 Keshni hozir tozalash",
                "Vaqtinchalik fayllarni bir zumda tozalash",
                isDark ? 0xFF34D399 : 0xFF059669, v -> clearAppCache(context));
        addInfoRow(context, root, "📋 Sozlamalar hisobotini nusxalash (JSON)",
                "Faol sozlamalarni zaxira/ulashish uchun nusxalash",
                isDark ? 0xFFA78BFA : 0xFF7C3AED, v -> copyConfigReport(context));
        addInfoRow(context, root, "🔄 Yangilanishni tekshirish",
                "Joriy versiya: AktivedGram v" + APP_VERSION,
                isDark ? 0xFF60A5FA : 0xFF2563EB, v -> checkForUpdates(context));

        // Section 1: Core Engine (AyuConfig)
        addSectionTitle(context, root, "★ Asosiy Engine (Haqiqiy)", isDark ? 0xFF2AABEE : 0xFF0284C7);
        addSwitchRow(context, root, "Lokal Premium",
                "Client tomonidagi Premium imkoniyatlar",
                AyuConfig.getLocalPremium(), c -> {
                    AyuConfig.setLocalPremium(c);
                    AyuConfig.setSawLocalPremiumAlert(true);
                    notifyUi();
                });
        addSwitchRow(context, root, "Reklamasiz rejim (AdBlock)",
                "Homiylik va reklama xabarlarini yashirish",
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
                "Cheklangan kanallarda ham yuklab olish tugmasi",
                AyuConfig.getForceShowDownloadButtons(), AyuConfig::setForceShowDownloadButtons);
        addSwitchRow(context, root, "Skrinshot holatini ko'rsatish",
                "Maxfiy skrinshot xabarlarini boshqarish",
                AyuConfig.getShowScreenshot(), AyuConfig::setShowScreenshot);
        addSwitchRow(context, root, "Arvoh (Ghost) holatini ko'rsatish",
                "Sarlavhada Arvoh rejimi belgisini ko'rsatish",
                AyuConfig.getDisplayGhostStatus(), AyuConfig::setDisplayGhostStatus);

        // Section 2: Speed & Network
        addSectionTitle(context, root, "⚡ Tezlik va Tarmoq", isDark ? 0xFF00D4FF : 0xFF0369A1);
        addSwitchRow(context, root, "Ultra Yuklab olish (4x+)",
                "Katta video va fayllarni maksimal tezlikda yuklash",
                ExteraConfig.getDownloadSpeedBoost() >= 2,
                c -> ExteraConfig.setDownloadSpeedBoost(c ? 2 : 0));
        addSwitchRow(context, root, "Tezkor yuklash (Upload Boost)",
                "Video va hujjatlarni yuqori tezlikda yuborish",
                ExteraConfig.getUploadSpeedBoost(), ExteraConfig::setUploadSpeedBoost);
        addSwitchRow(context, root, "Bildirishnoma kechikishini o'chirish",
                "Xabarlar kelishi bilanoq darhol push chiqarish",
                ExteraConfig.getDisableNotificationDelay(), ExteraConfig::setDisableNotificationDelay);
        addSwitchRow(context, root, "Zalgo matn filtri",
                "Buzuq/qotiradigan belgili xabarlarni tozalash",
                ExteraConfig.getFilterZalgo(), ExteraConfig::setFilterZalgo);

        // Section 3: Design & UI
        addSectionTitle(context, root, "🎨 Dizayn va Zamonaviy Uslub", isDark ? 0xFFA78BFA : 0xFF7C3AED);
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

        // Section 4: Privacy & Comfort
        addSectionTitle(context, root, "🛡 Maxfiylik va Qulaylik", isDark ? 0xFF34D399 : 0xFF059669);
        addSwitchRow(context, root, "Telefon raqamni yashirish",
                "Sozlamalar va menyuda skrinshot uchun xavfsiz",
                ExteraConfig.getHidePhoneNumber(), c -> {
                    ExteraConfig.setHidePhoneNumber(c);
                    notifyUi();
                });
        addSwitchRow(context, root, "Istoriyalarni (Stories) yashirish",
                "Chatlar tepasidagi istoriyalarni yashirish",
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
                "Musiqa matnini internetdan topish",
                ExteraConfig.getLyricsOnline(), ExteraConfig::setLyricsOnline);

        // Rasmiy havola
        addSectionTitle(context, root, "📢 Rasmiy havola", isDark ? 0xFF2AABEE : 0xFF0284C7);
        addInfoRow(context, root, "@aktivedgram kanali",
                "Yangiliklar, yangi APK va qo'llab-quvvatlash",
                isDark ? 0xFF2AABEE : 0xFF0284C7, v -> Browser.openUrl(context, "https://t.me/aktivedgram"));

        fragmentView = scrollView;
        return fragmentView;
    }

    private void showTextStylizerDialog(Context context) {
        EditText et = new EditText(context);
        et.setHint("Matn yozing (masalan: AktivedGram)");
        new AlertDialog.Builder(context)
                .setTitle("Matn bezagi (Stylizer)")
                .setView(et)
                .setPositiveButton("Tanlash", (d, w) -> {
                    String s = et.getText().toString().trim();
                    if (s.isEmpty()) s = "AktivedGram";
                    String spaced = s.replaceAll("(.)", "$1 ").trim();
                    String[] styles = {
                            "✨ " + s + " ✨",
                            "【 " + s + " 】",
                            "★ " + s.toUpperCase() + " ★",
                            "「" + s + "」",
                            spaced,
                            "『" + s + "』"
                    };
                    new AlertDialog.Builder(context)
                            .setTitle("Uslubni tanlang (nusxalanadi)")
                            .setItems(styles, (d2, idx) -> copyText(context, styles[idx]))
                            .show();
                })
                .setNegativeButton("Bekor", null)
                .show();
    }

    private void showPasswordGenDialog(Context context) {
        String[] labels = {"8 belgili", "12 belgili (Tavsiya)", "16 belgili (Kuchli)", "24 belgili (Maksimal)"};
        int[] lens = {8, 12, 16, 24};
        new AlertDialog.Builder(context)
                .setTitle("Parol generator")
                .setItems(labels, (d, which) -> {
                    String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%&*";
                    SecureRandom rnd = new SecureRandom();
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < lens[which]; i++) {
                        sb.append(chars.charAt(rnd.nextInt(chars.length())));
                    }
                    String pw = sb.toString();
                    copyText(context, pw);
                    new AlertDialog.Builder(context)
                            .setTitle("Tayyor parol (nusxalandi)")
                            .setMessage(pw)
                            .setPositiveButton("OK", null)
                            .show();
                })
                .show();
    }

    private void showQuickOpenDialog(Context context) {
        EditText et = new EditText(context);
        et.setHint("@username yoki t.me/...");
        new AlertDialog.Builder(context)
                .setTitle("Chat / Username tez ochish")
                .setView(et)
                .setPositiveButton("Ochish", (d, w) -> {
                    String raw = et.getText().toString().trim();
                    if (raw.isEmpty()) return;
                    if (raw.startsWith("@")) raw = "https://t.me/" + raw.substring(1);
                    else if (!raw.startsWith("http")) raw = "https://t.me/" + raw;
                    Browser.openUrl(context, raw);
                })
                .setNegativeButton("Bekor", null)
                .show();
    }

    private void showNotesDialog(Context context) {
        EditText et = new EditText(context);
        et.setMinLines(4);
        et.setGravity(Gravity.TOP | Gravity.START);
        et.setText(prefs.getString(NOTES_KEY, ""));
        et.setHint("Shaxsiy qaydlaringizni bu yerga yozing...");
        new AlertDialog.Builder(context)
                .setTitle("Shaxsiy Qaydlar (Mini Notes)")
                .setView(et)
                .setPositiveButton("Saqlash", (d, w) -> {
                    prefs.edit().putString(NOTES_KEY, et.getText().toString()).apply();
                    Toast.makeText(context, "Qaydlar saqlandi!", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Nusxalash", (d, w) -> copyText(context, et.getText().toString()))
                .setNegativeButton("Yopish", null)
                .show();
    }

    private void copyConfigReport(Context context) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("app", "AktivedGram");
            obj.put("version", APP_VERSION);
            obj.put("localPremium", AyuConfig.getLocalPremium());
            obj.put("disableAds", AyuConfig.getDisableAds());
            obj.put("saveDeleted", AyuConfig.getSaveDeletedMessages());
            obj.put("saveEdited", AyuConfig.getSaveMessagesHistory());
            obj.put("downloadBoost", ExteraConfig.getDownloadSpeedBoost());
            obj.put("uploadBoost", ExteraConfig.getUploadSpeedBoost());
            obj.put("hidePhone", ExteraConfig.getHidePhoneNumber());
            obj.put("exactNumbers", ExteraConfig.getDisableNumberRounding());
            copyText(context, obj.toString(2));
        } catch (Exception e) {
            Toast.makeText(context, "Xatolik yuz berdi", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyText(Context context, String txt) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("AktivedGram", txt));
            Toast.makeText(context, "Nusxalandi!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showQuickRepliesDialog(Context context) {
        String raw = prefs.getString(QUICK_REPLIES_KEY, "Assalomu alaykum!\nHozir bandman, tez orada javob beraman.\nRahmat!");
        List<String> list = new ArrayList<>();
        if (raw != null && !raw.isEmpty()) {
            for (String s : raw.split("\n")) {
                if (!s.trim().isEmpty()) list.add(s.trim());
            }
        }
        String[] arr = list.toArray(new String[0]);
        new AlertDialog.Builder(context)
                .setTitle("Tez javoblar (bosib nusxalang)")
                .setItems(arr, (d, which) -> copyText(context, arr[which]))
                .setPositiveButton("+ Yangi qo'shish", (d, w) -> {
                    EditText et = new EditText(context);
                    et.setHint("Shablon matnini kiriting...");
                    new AlertDialog.Builder(context)
                            .setTitle("Yangi tez javob")
                            .setView(et)
                            .setPositiveButton("Saqlash", (d2, w2) -> {
                                String txt = et.getText().toString().trim();
                                if (!txt.isEmpty()) {
                                    list.add(txt);
                                    StringBuilder sb = new StringBuilder();
                                    for (int i = 0; i < list.size(); i++) {
                                        if (i > 0) sb.append("\n");
                                        sb.append(list.get(i));
                                    }
                                    prefs.edit().putString(QUICK_REPLIES_KEY, sb.toString()).apply();
                                    Toast.makeText(context, "Saqlandi!", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("Bekor", null)
                            .show();
                })
                .setNegativeButton("Yopish", null)
                .show();
    }

    private void showAutoCacheDialog(Context context) {
        String[] labels = {"250 MB", "500 MB (Tavsiya)", "1 GB (1024 MB)", "O'chiq"};
        int[] values = {250, 500, 1024, 0};
        new AlertDialog.Builder(context)
                .setTitle("Avtomatik kesh nazorati")
                .setItems(labels, (d, which) -> {
                    prefs.edit().putInt(AUTO_CACHE_LIMIT_MB_KEY, values[which]).apply();
                    Toast.makeText(context, "Limit saqlandi: " + labels[which], Toast.LENGTH_SHORT).show();
                    if (values[which] > 0) maybeAutoCleanCache(context);
                })
                .show();
    }

    private void maybeAutoCleanCache(Context context) {
        int limitMb = prefs.getInt(AUTO_CACHE_LIMIT_MB_KEY, 500);
        if (limitMb <= 0) return;
        long sizeBytes = getDirSize(context.getCacheDir());
        long limitBytes = (long) limitMb * 1024L * 1024L;
        if (sizeBytes > limitBytes) {
            long deleted = deleteDir(context.getCacheDir());
            double mb = deleted / (1024.0 * 1024.0);
            Toast.makeText(context, String.format("Avto-kesh tozalandi: %.1f MB", mb), Toast.LENGTH_SHORT).show();
        }
    }

    private void checkForUpdates(Context context) {
        Toast.makeText(context, "Yangilanish tekshirilmoqda...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String msg;
            boolean openChannel = false;
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(UPDATE_API_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                int code = conn.getResponseCode();
                if (code == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject obj = new JSONObject(sb.toString());
                    String tag = obj.optString("tag_name", APP_VERSION);
                    msg = "Eng so'nggi versiya: " + tag + "\nSizdagi versiya: v" + APP_VERSION;
                    openChannel = !tag.contains(APP_VERSION);
                } else {
                    msg = "Sizda eng so'nggi versiya: AktivedGram v" + APP_VERSION + "\nYangilanishlar: @aktivedgram";
                }
                conn.disconnect();
            } catch (Exception e) {
                msg = "Tekshirishda xatolik. Yangilanishlar uchun @aktivedgram kanalini oching.";
            }
            String finalMsg = msg;
            boolean finalOpen = openChannel;
            new Handler(Looper.getMainLooper()).post(() -> {
                AlertDialog.Builder b = new AlertDialog.Builder(context)
                        .setTitle("AktivedGram Yangilanish")
                        .setMessage(finalMsg)
                        .setNegativeButton("OK", null);
                b.setPositiveButton(finalOpen ? "Yuklab olish" : "@aktivedgram", (d, w) ->
                        Browser.openUrl(context, "https://t.me/aktivedgram"));
                b.show();
            });
        }).start();
    }

    private void addAdminStatsCard(Context context, LinearLayout root) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int p = dp(context, 15);
        card.setPadding(p, p, p, p);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                isDark ? new int[]{0xFF172554, 0xFF0F172A} : new int[]{0xFFFFFBEB, 0xFFFEF3C7}
        );
        bg.setCornerRadius(dp(context, 16));
        bg.setStroke(dp(context, 1), isDark ? 0xFFFBBF24 : 0xFFD97706);
        card.setBackground(bg);

        int activeAccounts = UserConfig.getActivatedAccountsCount();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        long freeMb = mi.availMem / (1024 * 1024);
        long cacheMb = getDirSize(context.getCacheDir()) / (1024 * 1024);

        TextView head = new TextView(context);
        head.setText("★ Live Admin Statistika");
        head.setTextColor(isDark ? 0xFFFCD34D : 0xFF92400E);
        head.setTextSize(15);
        card.addView(head);

        TextView stats = new TextView(context);
        stats.setText("• Bu qurilmadagi akkauntlar: " + activeAccounts + " ta\n"
                + "• Lokal Premium: " + (AyuConfig.getLocalPremium() ? "YOQILGAN ✅" : "O'CHIQ") + "\n"
                + "• Download Boost: " + (ExteraConfig.getDownloadSpeedBoost() >= 2 ? "ULTRA 4x+ ⚡" : "Oddiy") + "\n"
                + "• Kesh: " + cacheMb + " MB  |  Bo'sh RAM: " + freeMb + " MB");
        stats.setTextColor(isDark ? 0xFFE2E8F0 : 0xFF451A03);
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
        long cacheMb = getDirSize(context.getCacheDir()) / (1024 * 1024);

        double freeDiskGb = 0;
        double totalDiskGb = 0;
        try {
            StatFs sf = new StatFs(Environment.getDataDirectory().getPath());
            freeDiskGb = (sf.getAvailableBytes()) / (1024.0 * 1024.0 * 1024.0);
            totalDiskGb = (sf.getTotalBytes()) / (1024.0 * 1024.0 * 1024.0);
        } catch (Exception ignored) {
        }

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
                + "Mavzu: " + (isDark ? "Tungi (Dark)" : "Quyoshli (Light)") + "\n"
                + "Lokal Premium: " + (AyuConfig.getLocalPremium() ? "YOQILGAN" : "O'CHIQ") + "\n"
                + "Download Boost: " + ExteraConfig.getDownloadSpeedBoost() + "\n"
                + "Versiya: AktivedGram v" + APP_VERSION + "\n"
                + "Android: " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n"
                + "Qurilma: " + Build.MANUFACTURER + " " + Build.MODEL + "\n"
                + "RAM (bo'sh / jami): " + freeMb + " MB / " + totalMb + " MB\n"
                + String.format("Xotira (bo'sh / jami): %.1f GB / %.1f GB\n", freeDiskGb, totalDiskGb)
                + "Kesh hajmi: " + cacheMb + " MB\n"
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

    private long getDirSize(File dir) {
        if (dir == null || !dir.exists()) return 0;
        long bytes = 0;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                bytes += f.isDirectory() ? getDirSize(f) : f.length();
            }
        }
        return bytes;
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
                new int[]{0xFF0B3B8C, 0xFF1565C0, 0xFF0EA5E9}
        );
        bg.setCornerRadius(dp(context, 20));
        box.setBackground(bg);

        ImageView logo = new ImageView(context);
        logo.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(dp(context, 64), dp(context, 64));
        imgLp.bottomMargin = dp(context, 8);
        box.addView(logo, imgLp);

        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(
                logo,
                PropertyValuesHolder.ofFloat("scaleX", 1f, 1.09f),
                PropertyValuesHolder.ofFloat("scaleY", 1f, 1.09f)
        );
        pulse.setDuration(1500);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();

        TextView title = new TextView(context);
        title.setText("AktivedGram Pro");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(21);
        box.addView(title);

        TextView sub = new TextView(context);
        sub.setText((isDark ? "Tungi Rejim" : "Quyoshli Rejim") + " • v" + APP_VERSION + " • 40+ Funksiya");
        sub.setTextColor(0xFFE0F2FE);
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
        tv.setTextSize(12);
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
        card.setColor(cardColor);
        card.setCornerRadius(dp(context, 15));
        card.setStroke(dp(context, 1), cardStrokeColor);
        row.setBackground(card);

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(titleColorPrimary);
        tvTitle.setTextSize(15);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(context);
        tvSub.setText(subtitle);
        tvSub.setTextColor(subtitleColor);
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
        card.setColor(cardColor);
        card.setCornerRadius(dp(context, 15));
        card.setStroke(dp(context, 1), cardStrokeColor);
        row.setBackground(card);

        TextView tvTitle = new TextView(context);
        tvTitle.setText(title);
        tvTitle.setTextColor(titleColor);
        tvTitle.setTextSize(15);
        row.addView(tvTitle);

        TextView tvSub = new TextView(context);
        tvSub.setText(subtitle);
        tvSub.setTextColor(subtitleColor);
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
        long delay = Math.min(animIndex * 24L, 380L);
        animIndex++;
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(320)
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
