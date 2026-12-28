package com.qingfeng.tongchuan;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** InstantEcho（同傳翻譯）Android 版：介面比照 Muse 小工具 tong-chuan-fan-yi。 */
public class MainActivity extends Activity {
    // name, localeTag, englishName(for prompt)
    static final String[][] LANGS = {
        {"繁體中文", "zh-TW", "Traditional Chinese"},
        {"日文", "ja-JP", "Japanese"},
        {"英文", "en-US", "English"},
        {"韓文", "ko-KR", "Korean"},
        {"簡體中文", "zh-CN", "Simplified Chinese"},
        {"法文", "fr-FR", "French"},
        {"德文", "de-DE", "German"},
        {"西班牙文", "es-ES", "Spanish"},
        {"泰文", "th-TH", "Thai"},
        {"越南文", "vi-VN", "Vietnamese"},
        {"印尼文", "id-ID", "Indonesian"},
        {"俄文", "ru-RU", "Russian"},
    };
    static final int REQ_AUDIO = 1, REQ_MODEL = 2;
    static final String LICENSE_VERSION = "0.5.1";
    static final String LATEST_RELEASE_API = "https://api.github.com/repos/aneterw/InstantEcho/releases/latest";
    static final int BG = 0xFF14181D, CARD = 0xFF1E242C, FG = 0xFFE8ECF1, DIM = 0xFF8A94A3, ACCENT = 0xFFF5C542;
    static final int TURN_ON = 0xFF6B5510, LISTEN_ACTIVE = 0xFF1F6F54, BTN_BG = 0xFF2A323D;
    static final long SILENCE_COMMIT_MS = 2800L;
    static final long RECOGNIZER_MIN_LENGTH_MS = 15000L;
    static final long RECOGNIZER_COMPLETE_SILENCE_MS = 3500L;
    static final long RECOGNIZER_POSSIBLY_COMPLETE_MS = 3000L;

    SharedPreferences prefs;
    Handler ui = new Handler(Looper.getMainLooper());
    ExecutorService exec = Executors.newSingleThreadExecutor();
    TextToSpeech tts; boolean ttsReady = false;
    SpeechRecognizer recognizer;
    boolean listening = false, speaking = false;
    boolean inSpeech = false, suppressCancelError = false;
    int listenSide = 0; // 0 = 語言A, 1 = 語言B
    boolean turnTaking = true;
    StringBuilder pendingUtterance = new StringBuilder();
    int pendingSrc = 0, pendingTgt = 1;
    long lastSpeechTextAt = 0L;
    Runnable commitRunnable = this::commitPendingUtterance;
    Runnable restartRunnable = () -> { if (listening && !speaking) startRecognizer(); };

    Spinner spinA, spinB, spinModel, uiLangSpinner;
    TextView stageTrans, stageOrig, status, modeHint, modelStatus, testLocalResult, testThirdResult, histHeader, upgradeBadge;
    Button btnListen, btnSpeakTrans, btnSpeakOrig, chipA, chipB, chipTurn;
    EditText typedInput, baseUrlInput, apiKeyInput, modelInput;
    Switch swAutoRead, swWake;
    RadioButton rbLocal, rbThird;
    LinearLayout historyBox, localBox, thirdBox;
    String curTrans = "", curOrig = ""; int curTransLang = 1, curOrigLang = 0;
    List<String> modelIds = new ArrayList<>();
    String latestVersion = null, latestApkUrl = null;
    long updateDownloadId = -1;
    BroadcastReceiver downloadReceiver;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    int langA() { return spinA.getSelectedItemPosition(); }
    int langB() { return spinB.getSelectedItemPosition(); }
    int srcLang() { return listenSide == 0 ? langA() : langB(); }
    int tgtLang() { return listenSide == 0 ? langB() : langA(); }

    TextView tv(String s, float size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(dp(4), dp(4), dp(4), dp(4)); return t;
    }
    Button btn(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(FG);
        b.setBackgroundColor(BTN_BG); b.setPadding(dp(10), dp(6), dp(10), dp(6));
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3)); b.setLayoutParams(lp); return b;
    }
    Button iconBtn(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(FG); b.setTextSize(14);
        b.setBackgroundColor(BTN_BG); b.setPadding(dp(4), dp(4), dp(4), dp(4));
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setAllCaps(false); b.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(36), dp(36));
        lp.setMargins(dp(4), dp(2), 0, dp(2)); b.setLayoutParams(lp); return b;
    }
    Button chipBtn(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(FG); b.setTextSize(13);
        b.setBackgroundColor(BTN_BG); b.setPadding(dp(4), dp(7), dp(4), dp(7));
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setAllCaps(false); b.setGravity(Gravity.CENTER);
        b.setSingleLine(false); b.setLines(2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), dp(3), dp(3), dp(3)); b.setLayoutParams(lp); return b;
    }
    LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL); return l;
    }
    LinearLayout card() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(CARD); l.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6)); l.setLayoutParams(lp); return l;
    }
    EditText input(String hint, boolean password) {
        EditText e = new EditText(this); e.setHint(hint); e.setTextColor(FG);
        e.setHintTextColor(DIM); e.setBackgroundColor(0xFF262E38);
        e.setPadding(dp(10), dp(8), dp(10), dp(8));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(4)); e.setLayoutParams(lp); return e;
    }
    Spinner langSpinner(int sel) {
        List<String> names = new ArrayList<>();
        for (String[] l : LANGS) names.add(l[0]);
        Spinner s = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, names) {
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                View v = super.getView(pos, cv, parent);
                if (v instanceof TextView) {
                    TextView t = (TextView) v;
                    t.setTextColor(FG); t.setTextSize(14);
                    t.setSingleLine(true);
                    t.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    t.setPadding(dp(8), dp(8), dp(4), dp(8));
                }
                return v;
            }
        };
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(ad); s.setSelection(sel); s.setBackgroundColor(0xFF262E38);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        s.setLayoutParams(lp);
        return s;
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("tongchuan", MODE_PRIVATE);
        String uiCode = prefs.getString("uiLang", null);
        if (uiCode == null) {
            uiCode = Lang.detectCode();
            prefs.edit().putString("uiLang", uiCode).apply();
        }
        Lang.set(uiCode);
        buildUi();
        enforceLicenseAgreement();
        initTts();
        applyWake();
        updateChips();
        renderHistory();
        String mn = prefs.getString("modelName", "");
        if (!mn.isEmpty()) modelStatus.setText(Lang.f("已匯入模型：%s（尚未載入，按「載入模型」或測試翻譯會自動載入）", mn));
        checkForUpdate();
    }

    String readLicenseText() {
        try (InputStream in = getAssets().open("LICENSE.md")) {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
            return new String(bo.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return Lang.t("使用本應用程式前，請閱讀並同意 LICENSE.md 之授權條款與免責聲明。\n\n"
                + "Please read and agree to the license terms and disclaimer in LICENSE.md before using this app.");
        }
    }

    void enforceLicenseAgreement() {
        if (LICENSE_VERSION.equals(prefs.getString("licenseAcceptedVersion", ""))) return;
        AlertDialog dlg = new AlertDialog.Builder(this)
            .setTitle(Lang.t("授權條款與免責聲明 / License & Disclaimer"))
            .setMessage(readLicenseText())
            .setCancelable(false)
            .setPositiveButton(Lang.t("同意並繼續 / Agree & Continue"),
                (d, w) -> prefs.edit().putString("licenseAcceptedVersion", LICENSE_VERSION).apply())
            .setNegativeButton(Lang.t("不同意並離開 / Decline & Exit"), (d, w) -> finishAndRemoveTask())
            .create();
        dlg.setCanceledOnTouchOutside(false);
        dlg.show();
    }

    void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(BG);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(10), dp(12), dp(24));
        scroll.addView(root);
        LinearLayout topRow = row();
        TextView title = tv("InstantEcho", 22, FG);
        title.setPadding(dp(2), dp(0), dp(2), dp(2));
        topRow.addView(title);
        upgradeBadge = tv("", 11, 0xFF14181D);
        upgradeBadge.setBackgroundColor(ACCENT);
        upgradeBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
        upgradeBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        upgradeBadge.setVisibility(View.GONE);
        upgradeBadge.setOnClickListener(v -> confirmUpgrade());
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.setMargins(dp(8), 0, dp(4), 0);
        topRow.addView(upgradeBadge, badgeLp);
        View topSpacer = new View(this);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        topRow.addView(topSpacer);
        uiLangSpinner = new Spinner(this);
        ArrayAdapter<String> uiAd = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, Lang.UI_NAMES) {
            @Override public View getView(int pos, View cv, ViewGroup parent) {
                View v = super.getView(pos, cv, parent);
                if (v instanceof TextView) {
                    TextView t = (TextView) v;
                    t.setTextColor(FG); t.setTextSize(12);
                    t.setSingleLine(true);
                    t.setPadding(dp(6), dp(6), dp(2), dp(6));
                }
                return v;
            }
        };
        uiAd.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        uiLangSpinner.setAdapter(uiAd);
        uiLangSpinner.setSelection(Lang.current);
        uiLangSpinner.setBackgroundColor(0xFF262E38);
        LinearLayout.LayoutParams uiLp = new LinearLayout.LayoutParams(dp(105), ViewGroup.LayoutParams.WRAP_CONTENT);
        uiLangSpinner.setLayoutParams(uiLp);
        uiLangSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) {
                if (i != Lang.current) {
                    saveSettings();
                    prefs.edit().putString("uiLang", Lang.code(i)).apply();
                    Lang.set(Lang.code(i));
                    ui.post(() -> recreate());
                }
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        topRow.addView(uiLangSpinner);
        root.addView(topRow);

        // 語言選擇（兩邊均分寬度、交換按鈕置中）
        LinearLayout langCard = card();
        langCard.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout lr = row();
        spinA = langSpinner(prefs.getInt("langA", 0));
        spinB = langSpinner(prefs.getInt("langB", 1));
        Button swap = btn("⇄");
        swap.setTextSize(17);
        swap.setPadding(dp(10), dp(6), dp(10), dp(6));
        LinearLayout.LayoutParams swapLp = new LinearLayout.LayoutParams(dp(44), dp(38));
        swapLp.setMargins(dp(6), 0, dp(6), 0);
        swap.setLayoutParams(swapLp);
        swap.setGravity(Gravity.CENTER);
        swap.setOnClickListener(v -> {
            int a = langA(); spinA.setSelection(langB()); spinB.setSelection(a);
            saveSettings(); updateChips();
            if (listening) { commitPendingUtterance(); restartRecognizerNow(); }
        });
        lr.addView(spinA); lr.addView(swap); lr.addView(spinB);
        langCard.addView(lr);
        android.widget.AdapterView.OnItemSelectedListener sel = new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) { saveSettings(); updateChips(); }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        };
        spinA.setOnItemSelectedListener(sel); spinB.setOnItemSelectedListener(sel);
        root.addView(langCard);

        // 舞台：大字譯文（加大顯示空間）/ 間距 / 小字原文
        LinearLayout stage = card();
        stage.setMinimumHeight(dp(260));
        stage.setPadding(dp(14), dp(16), dp(10), dp(16));
        LinearLayout tr = row();
        tr.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tr.setLayoutParams(trLp);
        stageTrans = tv(Lang.t("譯文會顯示在這裡"), 32, FG);
        stageTrans.setMinHeight(dp(155));
        stageTrans.setGravity(Gravity.CENTER_VERTICAL);
        stageTrans.setLineSpacing(0, 1.15f);
        stageTrans.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnSpeakTrans = iconBtn("🔊");
        btnSpeakTrans.setOnClickListener(v -> speak(curTrans, curTransLang));
        tr.addView(stageTrans); tr.addView(btnSpeakTrans);
        stage.addView(tr);
        View gap = new View(this);
        gap.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(22)));
        stage.addView(gap);
        View divider = new View(this);
        divider.setBackgroundColor(0xFF2A323D);
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        stage.addView(divider);
        LinearLayout or = row();
        or.setPadding(0, dp(10), 0, 0);
        stageOrig = tv(Lang.t("原文顯示在這裡"), 16, DIM);
        stageOrig.setMinHeight(dp(52));
        stageOrig.setGravity(Gravity.CENTER_VERTICAL);
        stageOrig.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        btnSpeakOrig = iconBtn("🔊");
        btnSpeakOrig.setOnClickListener(v -> speak(curOrig, curOrigLang));
        or.addView(stageOrig); or.addView(btnSpeakOrig);
        stage.addView(or);
        root.addView(stage);

        // 聆聽控制
        LinearLayout listenCard = card();
        listenCard.setPadding(dp(10), dp(10), dp(10), dp(10));
        btnListen = btn(Lang.t("🎤 開始聆聽")); btnListen.setTextSize(17);
        LinearLayout.LayoutParams listenLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listenLp.setMargins(dp(3), dp(2), dp(3), dp(6));
        btnListen.setLayoutParams(listenLp);
        btnListen.setPadding(dp(12), dp(11), dp(12), dp(11));
        btnListen.setOnClickListener(v -> { if (listening) stopListening(); else startListening(); });
        listenCard.addView(btnListen);
        LinearLayout chips = row();
        chipTurn = chipBtn(Lang.t("輪流\n模式"));
        chipA = chipBtn(Lang.f("只聽\n%s", Lang.t("繁體中文")));
        chipB = chipBtn(Lang.f("只聽\n%s", Lang.t("日文")));
        chipTurn.setOnClickListener(v -> {
            turnTaking = !turnTaking;
            updateChips();
            if (listening) restartRecognizerNow();
        });
        chipA.setOnClickListener(v -> selectListenSide(0));
        chipB.setOnClickListener(v -> selectListenSide(1));
        chips.addView(chipTurn); chips.addView(chipA); chips.addView(chipB);
        listenCard.addView(chips);
        modeHint = tv("", 12, DIM);
        listenCard.addView(modeHint);
        status = tv("", 13, ACCENT);
        listenCard.addView(status);
        root.addView(listenCard);

        // 打字翻譯（輸入框與翻譯按鈕同一行）
        LinearLayout typeCard = card();
        typeCard.setPadding(dp(10), dp(8), dp(10), dp(8));
        LinearLayout typeRow = row();
        typedInput = input(Lang.t("打字翻譯（以目前聆聽語言為原文）"), false);
        LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        inputLp.setMargins(0, 0, dp(6), 0);
        typedInput.setLayoutParams(inputLp);
        typedInput.setSingleLine(false);
        typedInput.setMaxLines(3);
        Button btnTyped = btn(Lang.t("翻譯"));
        btnTyped.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams typedBtnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnTyped.setLayoutParams(typedBtnLp);
        btnTyped.setOnClickListener(v -> {
            String s = typedInput.getText().toString().trim();
            if (!s.isEmpty()) {
                typedInput.setText("");
                int src = srcLang(), tgt = tgtLang();
                doTranslate(s, src, tgt, true);
                if (turnTaking) {
                    listenSide = 1 - listenSide;
                    updateChips();
                    if (listening) restartRecognizerNow();
                }
            }
        });
        typeRow.addView(typedInput); typeRow.addView(btnTyped);
        typeCard.addView(typeRow);
        root.addView(typeCard);

        // 設定開關
        LinearLayout setCard = card();
        swAutoRead = new Switch(this); swAutoRead.setText(Lang.t("翻譯後直接朗讀")); swAutoRead.setTextColor(FG);
        swAutoRead.setChecked(prefs.getBoolean("autoRead", false));
        swAutoRead.setOnCheckedChangeListener((b, c) -> saveSettings());
        swWake = new Switch(this); swWake.setText(Lang.t("螢幕常亮")); swWake.setTextColor(FG);
        swWake.setChecked(prefs.getBoolean("wake", true));
        swWake.setOnCheckedChangeListener((b, c) -> { saveSettings(); applyWake(); });
        setCard.addView(swAutoRead); setCard.addView(swWake);
        root.addView(setCard);

        // 引擎選擇
        LinearLayout engCard = card();
        engCard.addView(tv(Lang.t("翻譯引擎"), 17, FG));
        RadioGroup rg = new RadioGroup(this); rg.setOrientation(LinearLayout.HORIZONTAL);
        rbLocal = new RadioButton(this); rbLocal.setText(Lang.t("本地模型")); rbLocal.setTextColor(FG);
        rbThird = new RadioButton(this); rbThird.setText(Lang.t("第三方 LLM")); rbThird.setTextColor(FG);
        rg.addView(rbLocal); rg.addView(rbThird);
        boolean useLocal = prefs.getBoolean("useLocal", true);
        rbLocal.setChecked(useLocal); rbThird.setChecked(!useLocal);
        rg.setOnCheckedChangeListener((g, id) -> { saveSettings(); updateEngineVisibility(); });
        engCard.addView(rg);
        localBox = buildLocalBox(); thirdBox = buildThirdBox();
        engCard.addView(localBox); engCard.addView(thirdBox);
        root.addView(engCard);
        updateEngineVisibility();

        // 對話紀錄
        LinearLayout histCard = card();
        LinearLayout hr = row();
        histHeader = tv(Lang.t("對話紀錄"), 17, FG);
        histHeader.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button clearAll = btn(Lang.t("清除紀錄"));
        final String clearLabel = Lang.t("清除紀錄"), clearConfirm = Lang.t("確定全部清除？");
        clearAll.setOnClickListener(v -> {
            if (clearConfirm.equals(clearAll.getText().toString())) {
                prefs.edit().putString("history", "[]").apply(); renderHistory(); clearAll.setText(clearLabel);
            } else { clearAll.setText(clearConfirm); ui.postDelayed(() -> clearAll.setText(clearLabel), 3000); }
        });
        hr.addView(histHeader); hr.addView(clearAll);
        histCard.addView(hr);
        historyBox = new LinearLayout(this); historyBox.setOrientation(LinearLayout.VERTICAL);
        histCard.addView(historyBox);
        root.addView(histCard);
        setContentView(scroll);
    }

    LinearLayout buildLocalBox() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(tv(Lang.t("本地模型（.gguf）：匯入後複製到 App 內部空間，翻譯完全在手機上跑，不用網路。"), 12, DIM));
        LinearLayout r = row();
        Button imp = btn(Lang.t("匯入模型檔案"));
        imp.setOnClickListener(v -> {
            Intent it = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            it.addCategory(Intent.CATEGORY_OPENABLE); it.setType("*/*");
            startActivityForResult(it, REQ_MODEL);
        });
        Button load = btn(Lang.t("載入模型"));
        load.setOnClickListener(v -> ensureModelLoaded(ms ->
            setStatus(Lang.f("模型載入完成，耗時 %d ms", ms)), err -> setStatus(err)));
        r.addView(imp); r.addView(load); box.addView(r);
        modelStatus = tv(Lang.t("尚未匯入模型（推薦：Hy-MT3-1.8B-Q4_K_M.gguf 或 HY-MT1.5-1.8B.Q4_K_M.gguf）"), 13, DIM);
        box.addView(modelStatus);
        Button test = btn(Lang.t("測試翻譯（看速度）"));
        testLocalResult = tv("", 13, FG);
        test.setOnClickListener(v -> {
            testLocalResult.setText(Lang.t("測試中…"));
            long t0 = System.currentTimeMillis();
            translateLocal("請問車站在哪裡？", 0, 1, (trans, info) ->
                testLocalResult.setText(Lang.f("譯文：%s\n%s，總耗時 %d ms", trans, info, System.currentTimeMillis() - t0)),
                err -> testLocalResult.setText(Lang.f("測試失敗：%s", err)));
        });
        box.addView(test); box.addView(testLocalResult);
        return box;
    }

    LinearLayout buildThirdBox() {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(tv(Lang.t("第三方 LLM（OpenAI 相容）：填 Base URL 與 API Key，搜尋模型後選擇，再測試翻譯看回傳時間。Key 只存在 App 私人空間、不顯示。"), 12, DIM));
        baseUrlInput = input(Lang.t("Base URL，例如 https://integrate.api.nvidia.com/v1"), false);
        baseUrlInput.setText(prefs.getString("baseUrl", ""));
        apiKeyInput = input("API Key", true);
        apiKeyInput.setText(prefs.getString("apiKey", ""));
        box.addView(baseUrlInput); box.addView(apiKeyInput);
        LinearLayout r = row();
        Button search = btn(Lang.t("搜尋模型"));
        search.setOnClickListener(v -> searchModels());
        Button save = btn(Lang.t("儲存設定"));
        save.setOnClickListener(v -> { saveSettings(); toast(Lang.t("已儲存")); });
        r.addView(search); r.addView(save); box.addView(r);
        spinModel = new Spinner(this); spinModel.setBackgroundColor(0xFF262E38);
        spinModel.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) {
                if (i >= 0 && i < modelIds.size()) modelInput.setText(modelIds.get(i));
            }
            public void onNothingSelected(android.widget.AdapterView<?> p) {}
        });
        box.addView(spinModel);
        modelInput = input(Lang.t("模型名稱（搜尋後選擇，或直接輸入）"), false);
        modelInput.setText(prefs.getString("thirdModel", ""));
        box.addView(modelInput);
        Button test = btn(Lang.t("測試翻譯（看速度）"));
        testThirdResult = tv("", 13, FG);
        test.setOnClickListener(v -> {
            saveSettings(); testThirdResult.setText(Lang.t("測試中…"));
            translateThird("請問車站在哪裡？", 0, 1,
                (trans, info) -> testThirdResult.setText(Lang.f("譯文：%s\n%s", trans, info)),
                err -> testThirdResult.setText(Lang.f("測試失敗：%s", err)));
        });
        box.addView(test); box.addView(testThirdResult);
        return box;
    }

    void updateEngineVisibility() {
        boolean local = rbLocal.isChecked();
        localBox.setVisibility(local ? View.VISIBLE : View.GONE);
        thirdBox.setVisibility(local ? View.GONE : View.VISIBLE);
    }
    void selectListenSide(int side) {
        if (pendingUtterance.length() > 0 && listenSide != side) {
            commitPendingUtterance();
        }
        listenSide = side;
        updateChips();
        if (listening) restartRecognizerNow();
    }
    void updateChips() {
        String nameA = Lang.t(LANGS[langA()][0]), nameB = Lang.t(LANGS[langB()][0]);
        String curName = Lang.t(LANGS[srcLang()][0]);
        if (turnTaking) {
            chipTurn.setText(Lang.t("輪流\n模式✓"));
            chipTurn.setBackgroundColor(TURN_ON);
            chipA.setText(listenSide == 0 ? Lang.f("● 聽\n%s", nameA) : Lang.f("先聽\n%s", nameA));
            chipB.setText(listenSide == 1 ? Lang.f("● 聽\n%s", nameB) : Lang.f("先聽\n%s", nameB));
            chipA.setBackgroundColor(listenSide == 0 ? LISTEN_ACTIVE : BTN_BG);
            chipB.setBackgroundColor(listenSide == 1 ? LISTEN_ACTIVE : BTN_BG);
            if (modeHint != null) modeHint.setText(Lang.f("輪流模式｜目前聽：%s（說完停頓後自動換另一邊）", curName));
        } else {
            chipTurn.setText(Lang.t("輪流\n模式"));
            chipTurn.setBackgroundColor(BTN_BG);
            chipA.setText(Lang.f("只聽\n%s", nameA));
            chipB.setText(Lang.f("只聽\n%s", nameB));
            chipA.setBackgroundColor(listenSide == 0 ? TURN_ON : BTN_BG);
            chipB.setBackgroundColor(listenSide == 1 ? TURN_ON : BTN_BG);
            if (modeHint != null) modeHint.setText(Lang.f("固定單向模式｜只聽：%s（不會自動換邊）", curName));
        }
        if (btnListen != null) {
            btnListen.setText(listening
                ? Lang.f("⏹ 停止聆聽（%s）", curName)
                : Lang.f("🎤 開始聆聽（%s）", curName));
        }
        if (listening) setStatus(Lang.f("聆聽中：%s%s", curName, Lang.t(turnTaking ? "（輪流模式）" : "（固定單向）")));
    }
    void setStatus(String s) { ui.post(() -> status.setText(s)); }
    void toast(String s) { ui.post(() -> Toast.makeText(this, s, Toast.LENGTH_SHORT).show()); }
    void applyWake() {
        if (swWake != null && swWake.isChecked())
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    void saveSettings() {
        SharedPreferences.Editor e = prefs.edit();
        if (spinA != null) { e.putInt("langA", langA()); e.putInt("langB", langB()); }
        if (swAutoRead != null) e.putBoolean("autoRead", swAutoRead.isChecked());
        if (swWake != null) e.putBoolean("wake", swWake.isChecked());
        if (rbLocal != null) e.putBoolean("useLocal", rbLocal.isChecked());
        if (baseUrlInput != null) e.putString("baseUrl", baseUrlInput.getText().toString().trim());
        if (apiKeyInput != null) e.putString("apiKey", apiKeyInput.getText().toString().trim());
        if (modelInput != null) e.putString("thirdModel", modelInput.getText().toString().trim());
        e.apply();
    }

    // ---------- TTS ----------
    void initTts() {
        tts = new TextToSpeech(this, st -> {
            ttsReady = st == TextToSpeech.SUCCESS;
            if (ttsReady) tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                public void onStart(String id) {}
                public void onDone(String id) { speaking = false; ui.post(() -> restartIfListening()); }
                public void onError(String id) { speaking = false; ui.post(() -> restartIfListening()); }
            });
        });
    }
    void speak(String text, int langIdx) {
        if (text == null || text.isEmpty()) return;
        if (!ttsReady) { toast(Lang.t("語音朗讀尚未就緒")); return; }
        if (speaking) { tts.stop(); speaking = false; restartIfListening(); return; }
        Locale loc = Locale.forLanguageTag(LANGS[langIdx][1]);
        int r = tts.setLanguage(loc);
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            toast(Lang.f("手機缺少%s語音，請到系統設定下載", Lang.t(LANGS[langIdx][0]))); return;
        }
        speaking = true;
        if (listening) cancelRecognizerQuietly();
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt");
    }

    // ---------- Speech recognition ----------
    boolean needsSpaceJoin(int langIdx) {
        // 中日韓泰無需空白分隔
        return langIdx != 0 && langIdx != 1 && langIdx != 3 && langIdx != 4 && langIdx != 8;
    }
    String appendText(String base, String add, int langIdx) {
        String a = add == null ? "" : add.trim();
        if (a.isEmpty()) return base;
        if (base == null || base.isEmpty()) return a;
        return needsSpaceJoin(langIdx) ? (base + " " + a) : (base + a);
    }
    void scheduleCommit(long delayMs) {
        ui.removeCallbacks(commitRunnable);
        ui.postDelayed(commitRunnable, delayMs);
    }
    void commitPendingUtterance() {
        ui.removeCallbacks(commitRunnable);
        if (pendingUtterance.length() == 0) return;
        long sinceText = System.currentTimeMillis() - lastSpeechTextAt;
        if (inSpeech && listening && sinceText < 10000L) {
            scheduleCommit(1200L);
            return;
        }
        String text = pendingUtterance.toString().trim();
        pendingUtterance.setLength(0);
        int s = pendingSrc, t = pendingTgt;
        if (text.isEmpty()) return;
        doTranslate(text, s, t, true);
        if (turnTaking) {
            listenSide = 1 - listenSide;
            updateChips();
            if (listening && !speaking) restartRecognizerNow();
        }
    }
    void cancelRecognizerQuietly() {
        ui.removeCallbacks(restartRunnable);
        if (recognizer != null) {
            suppressCancelError = true;
            try { recognizer.cancel(); } catch (Exception ignored) {}
        }
        inSpeech = false;
    }
    void restartRecognizerNow() {
        if (!listening || speaking) return;
        cancelRecognizerQuietly();
        ui.postDelayed(restartRunnable, 300);
    }
    void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO); return;
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { toast(Lang.t("此裝置沒有語音辨識服務")); return; }
        listening = true;
        inSpeech = false;
        pendingUtterance.setLength(0);
        ui.removeCallbacks(commitRunnable);
        startRecognizer();
        updateChips();
    }
    void stopListening() {
        listening = false;
        inSpeech = false;
        cancelRecognizerQuietly();
        if (pendingUtterance.length() > 0) {
            commitPendingUtterance();
        }
        updateChips();
        setStatus("");
    }
    void restartIfListening() {
        restartIfListening(450);
    }
    void restartIfListening(long delayMs) {
        if (!listening || speaking) return;
        ui.removeCallbacks(restartRunnable);
        ui.postDelayed(restartRunnable, delayMs);
    }
    void startRecognizer() {
        if (!listening || speaking) return;
        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this);
            recognizer.setRecognitionListener(new RecognitionListener() {
                public void onReadyForSpeech(Bundle p) { suppressCancelError = false; }
                public void onBeginningOfSpeech() {
                    if (pendingUtterance.length() > 0) inSpeech = true;
                }
                public void onRmsChanged(float v) {}
                public void onBufferReceived(byte[] b) {}
                public void onEndOfSpeech() {
                    inSpeech = false;
                    if (pendingUtterance.length() > 0) scheduleCommit(SILENCE_COMMIT_MS);
                }
                public void onError(int err) {
                    inSpeech = false;
                    if (suppressCancelError && err == SpeechRecognizer.ERROR_CLIENT) {
                        suppressCancelError = false;
                        return;
                    }
                    suppressCancelError = false;
                    if (!listening || speaking) return;
                    if (err == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) { stopListening(); toast(Lang.t("沒有麥克風權限")); return; }
                    if (err == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) {
                        cancelRecognizerQuietly();
                        restartIfListening(800);
                        return;
                    }
                    // NO_MATCH / SPEECH_TIMEOUT 時靜默等待重啟，不取消已排程的 commit 計時器
                    restartIfListening(450);
                }
                public void onResults(Bundle res) {
                    inSpeech = false;
                    suppressCancelError = false;
                    List<String> list = res.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty() && !list.get(0).trim().isEmpty()) {
                        String seg = list.get(0).trim();
                        if (pendingUtterance.length() == 0) {
                            pendingSrc = srcLang();
                            pendingTgt = tgtLang();
                        }
                        String merged = appendText(pendingUtterance.toString(), seg, pendingSrc);
                        pendingUtterance.setLength(0);
                        pendingUtterance.append(merged);
                        lastSpeechTextAt = System.currentTimeMillis();
                        final String display = merged;
                        ui.post(() -> {
                            stageOrig.setText(display);
                            setStatus(Lang.f("收到句子，停頓 %s 秒後確認說完（可繼續說）", SILENCE_COMMIT_MS / 1000.0));
                        });
                        scheduleCommit(SILENCE_COMMIT_MS);
                    }
                    restartIfListening(280);
                }
                public void onPartialResults(Bundle res) {
                    List<String> list = res.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty() && !list.get(0).trim().isEmpty()) {
                        String partial = list.get(0).trim();
                        inSpeech = true;
                        lastSpeechTextAt = System.currentTimeMillis();
                        if (pendingUtterance.length() > 0) {
                            // 仍在持續說話，延後確認送出
                            ui.removeCallbacks(commitRunnable);
                        }
                        String display = appendText(pendingUtterance.toString(), partial, pendingUtterance.length() > 0 ? pendingSrc : srcLang());
                        ui.post(() -> stageOrig.setText(display));
                    }
                }
                public void onEvent(int t, Bundle p) {}
            });
        }
        suppressCancelError = false;
        Intent it = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        it.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        it.putExtra(RecognizerIntent.EXTRA_LANGUAGE, LANGS[srcLang()][1]);
        it.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        it.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        it.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, RECOGNIZER_MIN_LENGTH_MS);
        it.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, RECOGNIZER_COMPLETE_SILENCE_MS);
        it.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, RECOGNIZER_POSSIBLY_COMPLETE_MS);
        try { recognizer.startListening(it); } catch (Exception e) { restartIfListening(600); }
    }
    @Override public void onRequestPermissionsResult(int req, String[] perms, int[] grants) {
        super.onRequestPermissionsResult(req, perms, grants);
        if (req == REQ_AUDIO && grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED) startListening();
        else if (req == REQ_AUDIO) toast(Lang.t("需要麥克風權限才能聆聽"));
    }

    // ---------- Translation dispatch ----------
    interface OkCb { void ok(String trans, String info); }
    interface ErrCb { void err(String msg); }

    void doTranslate(String text, int src, int tgt, boolean record) {
        ui.post(() -> { stageOrig.setText(text); stageTrans.setText(Lang.t("翻譯中…")); });
        OkCb ok = (trans, info) -> ui.post(() -> {
            curTrans = trans; curOrig = text; curTransLang = tgt; curOrigLang = src;
            stageTrans.setText(trans); stageOrig.setText(text);
            setStatus(info);
            if (record) { addHistory(text, trans, src, tgt); renderHistory(); }
            if (swAutoRead.isChecked()) speak(trans, tgt);
        });
        ErrCb err = msg -> ui.post(() -> { stageTrans.setText(Lang.t("翻譯失敗")); setStatus(msg); });
        if (rbLocal.isChecked()) translateLocal(text, src, tgt, ok, err);
        else translateThird(text, src, tgt, ok, err);
    }

    // ---------- Local model ----------
    File modelFile() { return new File(getFilesDir(), "model.gguf"); }
    void ensureModelLoaded(java.util.function.LongConsumer ok, ErrCb err) {
        exec.execute(() -> {
            try {
                if (LlamaBridge.nativeIsLoaded()) { ui.post(() -> ok.accept(0)); return; }
                File f = modelFile();
                if (!f.exists()) { ui.post(() -> err.err(Lang.t("尚未匯入模型，請先按「匯入模型檔案」"))); return; }
                ui.post(() -> modelStatus.setText(Lang.t("模型載入中…")));
                int threads = Math.max(2, Math.min(6, Runtime.getRuntime().availableProcessors() - 1));
                long ms = LlamaBridge.nativeLoad(f.getAbsolutePath(), threads);
                if (ms < 0) { String e = LlamaBridge.nativeLastError(); ui.post(() -> err.err(Lang.t(e))); return; }
                ui.post(() -> {
                    modelStatus.setText(Lang.f("已載入：%s（載入耗時 %d ms）",
                        prefs.getString("modelName", "model.gguf"), ms));
                    ok.accept(ms);
                });
            } catch (Throwable t) { ui.post(() -> err.err(Lang.f("本地引擎錯誤：%s", t.getMessage()))); }
        });
    }
    void translateLocal(String text, int src, int tgt, OkCb ok, ErrCb err) {
        ensureModelLoaded(loadMs -> exec.execute(() -> {
            try {
                String r = LlamaBridge.nativeTranslate(text, LANGS[src][2], LANGS[tgt][2]);
                if (r.startsWith("ERR\t")) { ui.post(() -> err.err(Lang.t(r.substring(4)))); return; }
                String[] parts = r.split("\t", 3);
                long ms = Long.parseLong(parts[0]);
                String info = Lang.f("本地模型翻譯耗時 %d ms（%s 秒），%s tok/s", ms,
                    String.format(Locale.US, "%.2f", ms / 1000.0), parts[1])
                    + (loadMs > 0 ? Lang.f("，模型載入 %d ms", loadMs) : "");
                String out = stripLeadingThink(parts[2]);
                if (out.isEmpty()) { ui.post(() -> err.err(Lang.t("模型沒有輸出譯文"))); return; }
                ui.post(() -> ok.ok(out, info));
            } catch (Throwable t) { ui.post(() -> err.err(Lang.f("本地推論錯誤：%s", t.getMessage()))); }
        }), err);
    }

    @Override protected void onActivityResult(int req, int result, Intent data) {
        super.onActivityResult(req, result, data);
        if (req != REQ_MODEL || result != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String name = "model.gguf";
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) name = c.getString(i);
            }
        } catch (Exception ignored) {}
        final String fname = name;
        modelStatus.setText(Lang.f("匯入中：%s（複製到 App 內部空間，大檔案需要一點時間）", fname));
        exec.execute(() -> {
            try {
                LlamaBridge.nativeUnload();
                File tmp = new File(getFilesDir(), "model.gguf.tmp");
                long total = 0;
                try (InputStream in = getContentResolver().openInputStream(uri);
                     OutputStream out = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[1 << 20]; int n;
                    while ((n = in.read(buf)) > 0) { out.write(buf, 0, n); total += n; }
                }
                File dest = modelFile();
                if (dest.exists()) dest.delete();
                if (!tmp.renameTo(dest)) throw new Exception(Lang.t("檔案搬移失敗"));
                prefs.edit().putString("modelName", fname).apply();
                long mb = total / (1024 * 1024);
                ui.post(() -> modelStatus.setText(Lang.f("已匯入：%s（%s MB），按「載入模型」或「測試翻譯」開始", fname, mb)));
            } catch (Exception e) {
                ui.post(() -> modelStatus.setText(Lang.f("匯入失敗：%s", e.getMessage())));
            }
        });
    }

    // ---------- Third-party LLM ----------
    String baseUrl() {
        String b = baseUrlInput.getText().toString().trim();
        while (b.endsWith("/")) b = b.substring(0, b.length() - 1);
        return b;
    }
    String http(String method, String urlStr, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000); c.setReadTimeout(60000);
        String key = apiKeyInput.getText().toString().trim();
        if (!key.isEmpty()) c.setRequestProperty("Authorization", "Bearer " + key);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = c.getOutputStream()) { os.write(body.getBytes(StandardCharsets.UTF_8)); }
        }
        int code = c.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
        StringBuilder sb = new StringBuilder();
        if (is != null) try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line; while ((line = br.readLine()) != null) sb.append(line);
        }
        if (code < 200 || code >= 300) throw new Exception("HTTP " + code + "：" + sb.toString());
        return sb.toString();
    }
    void searchModels() {
        saveSettings();
        if (baseUrl().isEmpty()) { toast(Lang.t("請先填 Base URL")); return; }
        testThirdResult.setText(Lang.t("搜尋模型中…"));
        exec.execute(() -> {
            try {
                long t0 = System.currentTimeMillis();
                String r = http("GET", baseUrl() + "/models", null);
                long ms = System.currentTimeMillis() - t0;
                JSONArray data = new JSONObject(r).optJSONArray("data");
                modelIds.clear();
                if (data != null) for (int i = 0; i < data.length(); i++)
                    modelIds.add(data.getJSONObject(i).optString("id"));
                ui.post(() -> {
                    ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, modelIds);
                    ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinModel.setAdapter(ad);
                    testThirdResult.setText(Lang.f("找到 %d 個模型（%d ms），請在上方下拉選單選擇", modelIds.size(), ms));
                });
            } catch (Exception e) {
                ui.post(() -> testThirdResult.setText(Lang.f("搜尋失敗：%s", e.getMessage())));
            }
        });
    }
    void translateThird(String text, int src, int tgt, OkCb ok, ErrCb err) {
        saveSettings();
        if (baseUrl().isEmpty()) { err.err(Lang.t("請先在第三方 LLM 設定填 Base URL")); return; }
        String model = modelInput.getText().toString().trim();
        if (model.isEmpty()) { err.err(Lang.t("請先搜尋並選擇模型")); return; }
        exec.execute(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("model", model);
                JSONArray msgs = new JSONArray();
                msgs.put(new JSONObject().put("role", "system").put("content",
                    "You are a professional simultaneous interpreter. Translate the user's "
                    + LANGS[src][2] + " utterance into " + LANGS[tgt][2]
                    + ". Output ONLY the translation, no explanation, no quotes."));
                msgs.put(new JSONObject().put("role", "user").put("content", text));
                body.put("messages", msgs);
                body.put("temperature", 0.1);
                long t0 = System.currentTimeMillis();
                String r = http("POST", baseUrl() + "/chat/completions", body.toString());
                long ms = System.currentTimeMillis() - t0;
                String content = stripLeadingThink(new JSONObject(r).getJSONArray("choices")
                    .getJSONObject(0).getJSONObject("message").optString("content").trim());
                if (content.isEmpty()) throw new Exception(Lang.t("模型沒有回傳譯文"));
                String info = Lang.f("第三方 LLM 回傳耗時 %d ms（%s 秒）", ms,
                    String.format(Locale.US, "%.2f", ms / 1000.0));
                ui.post(() -> ok.ok(content, info));
            } catch (Exception e) {
                ui.post(() -> err.err(Lang.f("第三方 LLM 失敗：%s", e.getMessage())));
            }
        });
    }

    // ---------- History ----------
    JSONArray history() {
        try { return new JSONArray(prefs.getString("history", "[]")); }
        catch (Exception e) { return new JSONArray(); }
    }
    void addHistory(String orig, String trans, int src, int tgt) {
        try {
            JSONArray h = history();
            JSONObject o = new JSONObject();
            o.put("orig", orig); o.put("trans", trans); o.put("src", src); o.put("tgt", tgt);
            o.put("ts", System.currentTimeMillis());
            JSONArray nh = new JSONArray(); nh.put(o);
            for (int i = 0; i < h.length() && i < 199; i++) nh.put(h.get(i));
            prefs.edit().putString("history", nh.toString()).apply();
        } catch (Exception ignored) {}
    }
    void renderHistory() {
        historyBox.removeAllViews();
        JSONArray h = history();
        histHeader.setText(Lang.f("對話紀錄（共 %d 句）", h.length()));
        for (int i = 0; i < h.length(); i++) {
            JSONObject o = h.optJSONObject(i); if (o == null) continue;
            final int idx = i;
            final String orig = o.optString("orig"), trans = o.optString("trans");
            final int src = o.optInt("src"), tgt = o.optInt("tgt");
            LinearLayout item = new LinearLayout(this); item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(dp(6), dp(8), dp(4), dp(8));
            // 譯文區塊：右側同一欄「朗讀在上、刪除在下」
            LinearLayout r1 = row();
            r1.setGravity(Gravity.TOP);
            TextView tt = tv(trans, 17, FG);
            tt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout actions1 = new LinearLayout(this);
            actions1.setOrientation(LinearLayout.VERTICAL);
            actions1.setGravity(Gravity.CENTER_HORIZONTAL);
            Button sp1 = iconBtn("🔊");
            LinearLayout.LayoutParams sp1Lp = new LinearLayout.LayoutParams(dp(46), dp(34));
            sp1Lp.setMargins(dp(4), dp(2), 0, dp(4));
            sp1.setLayoutParams(sp1Lp);
            sp1.setOnClickListener(v -> speak(trans, tgt));
            Button del = btn(Lang.t("刪除")); del.setTextSize(11);
            final String delLabel = Lang.t("刪除"), delConfirm = Lang.t("確定?");
            del.setPadding(dp(4), dp(4), dp(4), dp(4));
            LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(dp(46), dp(30));
            delLp.setMargins(dp(4), 0, 0, dp(2));
            del.setLayoutParams(delLp);
            del.setGravity(Gravity.CENTER);
            del.setOnClickListener(v -> {
                if (delConfirm.equals(del.getText().toString())) {
                    JSONArray nh = new JSONArray(); JSONArray cur = history();
                    for (int j = 0; j < cur.length(); j++) if (j != idx) nh.put(cur.opt(j));
                    prefs.edit().putString("history", nh.toString()).apply();
                    renderHistory();
                } else {
                    del.setText(delConfirm); del.setTextColor(0xFFFF6B6B);
                    ui.postDelayed(() -> { del.setText(delLabel); del.setTextColor(FG); }, 3000);
                }
            });
            actions1.addView(sp1); actions1.addView(del);
            r1.addView(tt); r1.addView(actions1);
            // 原文區塊：右側同欄對齊朗讀
            LinearLayout r2 = row();
            r2.setPadding(0, dp(4), 0, 0);
            TextView ot = tv(orig, 13, DIM);
            ot.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            Button sp2 = iconBtn("🔊");
            LinearLayout.LayoutParams sp2Lp = new LinearLayout.LayoutParams(dp(46), dp(32));
            sp2Lp.setMargins(dp(4), dp(2), 0, dp(2));
            sp2.setLayoutParams(sp2Lp);
            sp2.setOnClickListener(v -> speak(orig, src));
            r2.addView(ot); r2.addView(sp2);
            item.addView(r1); item.addView(r2);
            historyBox.addView(item);
            View div = new View(this); div.setBackgroundColor(0xFF2A323D);
            div.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            historyBox.addView(div);
        }
    }

    // ---------- Hide <think> blocks (Index-Translate-2B etc.) ----------
    static String stripLeadingThink(String s) {
        if (s == null) return "";
        int i = 0, n = s.length();
        while (true) {
            int j = i;
            while (j < n && Character.isWhitespace(s.charAt(j))) j++;
            if (s.startsWith("<think", j)) {
                int openEnd = s.indexOf(">", j);
                if (openEnd < 0) return "";
                int end = s.indexOf("</think", openEnd + 1);
                if (end < 0) return "";
                int closeEnd = s.indexOf(">", end);
                if (closeEnd < 0) return "";
                i = closeEnd + 1;
                continue;
            }
            if (s.startsWith("</think", j)) {
                int end = s.indexOf(">", j);
                if (end < 0) return "";
                i = end + 1;
                continue;
            }
            break;
        }
        return s.substring(i).trim();
    }

    // ---------- Auto update via GitHub Releases ----------
    String appVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "0.0.0";
        }
    }

    static int compareVersions(String a, String b) {
        String[] pa = (a == null ? "" : a).replaceFirst("^[vV]", "").split("[^0-9]+");
        String[] pb = (b == null ? "" : b).replaceFirst("^[vV]", "").split("[^0-9]+");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int x = 0, y = 0;
            try { if (i < pa.length && !pa[i].isEmpty()) x = Integer.parseInt(pa[i]); } catch (Exception ignored) {}
            try { if (i < pb.length && !pb[i].isEmpty()) y = Integer.parseInt(pb[i]); } catch (Exception ignored) {}
            if (x != y) return x < y ? -1 : 1;
        }
        return 0;
    }

    static String readStream(InputStream in) throws Exception {
        try (InputStream is = in) {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            return new String(bo.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    void checkForUpdate() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(LATEST_RELEASE_API).openConnection();
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setRequestProperty("User-Agent", "InstantEcho/" + appVersionName());
                c.setRequestProperty("Accept", "application/vnd.github+json");
                if (c.getResponseCode() != 200) return;
                JSONObject o = new JSONObject(readStream(c.getInputStream()));
                String ver = o.optString("tag_name", "").replaceFirst("^[vV]", "");
                String url = null;
                JSONArray assets = o.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        String name = a.optString("name", "");
                        if (name.endsWith(".apk")) {
                            url = a.optString("browser_download_url", "");
                            break;
                        }
                    }
                }
                if (ver.isEmpty() || url == null || url.isEmpty()) return;
                if (compareVersions(ver, appVersionName()) <= 0) return;
                final String fv = ver, fu = url;
                ui.post(() -> showUpgradeBadge(fv, fu));
            } catch (Exception ignored) {}
        }).start();
    }

    void showUpgradeBadge(String ver, String url) {
        latestVersion = ver;
        latestApkUrl = url;
        if (upgradeBadge != null && updateDownloadId < 0) {
            upgradeBadge.setText(Lang.f("可升級 v%s", ver));
            upgradeBadge.setVisibility(View.VISIBLE);
        }
    }

    void confirmUpgrade() {
        if (latestVersion == null || latestApkUrl == null) return;
        new AlertDialog.Builder(this)
            .setTitle(Lang.t("是否要升級到最新版本？"))
            .setMessage(Lang.f("最新版本：v%s\n目前版本：v%s\n\n將從 GitHub 下載安裝檔並更新，並重新開啟 APP。",
                latestVersion, appVersionName()))
            .setPositiveButton(Lang.t("確認"), (d, w) -> startUpdateDownload())
            .setNegativeButton(Lang.t("取消"), null)
            .show();
    }

    void startUpdateDownload() {
        if (latestApkUrl == null || latestVersion == null) return;
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            toast(Lang.t("請允許「安裝未知應用程式」後再點擊升級"));
            try {
                startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getPackageName())));
            } catch (Exception ignored) {}
            return;
        }
        try {
            if (downloadReceiver == null) {
                downloadReceiver = new BroadcastReceiver() {
                    @Override public void onReceive(Context ctx, Intent it) {
                        long id = it.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                        if (id != updateDownloadId) return;
                        DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                        Cursor c = dm.query(new DownloadManager.Query().setFilterById(id));
                        boolean ok = false;
                        if (c != null) {
                            try {
                                if (c.moveToFirst()) {
                                    int st = c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS));
                                    if (st == DownloadManager.STATUS_SUCCESSFUL) {
                                        Uri uri = dm.getUriForDownloadedFile(id);
                                        if (uri != null) {
                                            ok = true;
                                            toast(Lang.t("已下載更新，請依系統提示安裝"));
                                            if (upgradeBadge != null) upgradeBadge.setText(Lang.t("安裝更新中…"));
                                            Intent inst = new Intent(Intent.ACTION_VIEW);
                                            inst.setDataAndType(uri, "application/vnd.android.package-archive");
                                            inst.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                                            try { startActivity(inst); }
                                            catch (Exception e) { toast(Lang.f("更新失敗：%s", e.getMessage())); }
                                        }
                                    }
                                }
                            } finally { c.close(); }
                        }
                        if (!ok) {
                            updateDownloadId = -1;
                            toast(Lang.t("更新下載失敗"));
                            if (upgradeBadge != null && latestVersion != null)
                                upgradeBadge.setText(Lang.f("可升級 v%s", latestVersion));
                        }
                        try { unregisterReceiver(this); } catch (Exception ignored) {}
                        downloadReceiver = null;
                    }
                };
                IntentFilter f = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
                if (Build.VERSION.SDK_INT >= 33)
                    registerReceiver(downloadReceiver, f, Context.RECEIVER_EXPORTED);
                else
                    registerReceiver(downloadReceiver, f);
            }
            File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dir != null) {
                File old = new File(dir, "InstantEcho-v" + latestVersion + ".apk");
                if (old.exists()) old.delete();
            }
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(latestApkUrl));
            req.setTitle("InstantEcho v" + latestVersion);
            req.setDescription(Lang.t("下載最新版本安裝檔"));
            req.setMimeType("application/vnd.android.package-archive");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            req.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS,
                "InstantEcho-v" + latestVersion + ".apk");
            updateDownloadId = dm.enqueue(req);
            if (upgradeBadge != null) upgradeBadge.setText(Lang.t("下載更新中…"));
        } catch (Exception e) {
            updateDownloadId = -1;
            toast(Lang.f("更新失敗：%s", e.getMessage()));
        }
    }

    @Override protected void onDestroy() {
        if (downloadReceiver != null) {
            try { unregisterReceiver(downloadReceiver); } catch (Exception ignored) {}
            downloadReceiver = null;
        }
        saveSettings();
        ui.removeCallbacks(commitRunnable);
        ui.removeCallbacks(restartRunnable);
        if (recognizer != null) recognizer.destroy();
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
