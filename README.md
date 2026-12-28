# InstantEcho

<p align="center">
  <img src="assets/InstantEcho_icon_256.png" width="128" alt="InstantEcho icon">
</p>

<p align="center">
  <b>語言 / Language:</b>
  <a href="#繁體中文">繁體中文</a> ·
  <a href="#english">English</a>
</p>

<p align="center">
  <a href="https://github.com/aneterw/InstantEcho/releases/latest"><img src="https://img.shields.io/badge/version-v0.5.1-blue" alt="Version"></a>
  <a href="https://github.com/aneterw/InstantEcho/releases/latest"><img src="https://img.shields.io/badge/platform-Android%208.0%2B%20arm64--v8a-green" alt="Platform"></a>
  <a href="LICENSE.md"><img src="https://img.shields.io/badge/license-InstantEcho%20License%201.0-orange" alt="License"></a>
</p>

> 同傳翻譯 Android App — 選兩種語言，講其中一種，大字顯示另一種語言的翻譯，下方以小字顯示原文。
> Real-time simultaneous interpretation for Android — pick two languages, speak one, and see the translation in large text with the original below.

---

## 繁體中文

[English](#english) · [回到頂部](#instantecho)

### 專案簡介

**InstantEcho** 是一款 Android 同傳翻譯（即時語音翻譯）App。專案於 2026-12-28 由 Allen 命名為 InstantEcho，App 顯示名稱即為 InstantEcho，介面設計參考 Muse 同傳翻譯小工具。

你可以選擇兩種語言（預設為繁體中文＋日文，共支援 12 種語言），對著手機講其中一種語言，畫面會用大字顯示另一種語言的翻譯，並在下方隔一段距離以較小、較暗的文字顯示原文。翻譯引擎可二選一：**本地 .gguf 模型**（以 llama.cpp 在手機上推論，完全離線）或 **第三方 LLM**（OpenAI 相容 API）。

本專案不使用 Gradle，建置流程為 CMake（NDK）＋ aapt2 ＋ javac ＋ d8 ＋ zipalign ＋ apksigner，全部寫在 `build.sh` 中，一條指令完成。

### 功能特色

- **12 種語言**：繁體中文、日文、英文、韓文、簡體中文、法文、德文、西班牙文、泰文、越南文、印尼文、俄文；可自由選擇語言 A／語言 B，並可一鍵交換。
- **兩種聆聽模式**：
  - **輪流模式**：講完一句自動換聽另一種語言，適合兩人對話。
  - **只聽某語言**：固定聆聽一種語言，速度最快。
- **雙語對照舞台**：大字譯文在上，小字原文在下，並提供 🔊 朗讀按鈕（再按一次停止）。
- **翻譯後直接朗讀**：開關（預設關閉），可讓譯文自動朗讀。
- **打字翻譯**：不想說話時可直接輸入文字翻譯。
- **對話紀錄**：自動保存最近 200 句對話，可個別刪除（按兩次確認）或全部清除。
- **螢幕常亮**：開關（預設開啟），長時間對談不用一直操作螢幕。
- **本地模型（離線）**：匯入 `.gguf` 模型後，翻譯完全在手機上執行，不需要網路。
- **第三方 LLM**：支援 OpenAI 相容 API（例如 NVIDIA NIM），可搜尋模型、選擇模型並測試翻譯速度。
- **速度測試**：內建「測試翻譯（看速度）」，顯示譯文、翻譯耗時與每秒 token 數。
- **首次啟動授權同意**：App 內含 `LICENSE.md`，必須同意授權條款與免責聲明才能使用。
- **自動更新提示**：首頁標題旁的小徽章會在 GitHub 倉庫有新版本時顯示最新版本號，點擊後彈出「是否要升級到最新版本？」確認框；確認即從倉庫下載安裝檔並更新、重新開啟 App，取消則不做任何動作（不會自動彈窗打擾）。
- **介面多語切換**：右上角下拉選單可切換繁體中文、简体中文、English、日本語、Español（預設依手機語言自動判斷）。
- **思考區塊自動隱藏**：部分推理模型（如 `Index-Translate-2B.IQ4_XS.gguf`）會在譯文前輸出 thinking 區塊，App 會自動將其隱藏，只顯示譯文；其他模型與模式不受影響。

### 下載

- 最新版本：[**v0.5.1**](https://github.com/aneterw/InstantEcho/releases/tag/v0.5.1)
- 所有版本：[Releases](https://github.com/aneterw/InstantEcho/releases)
- 安裝檔：`InstantEcho-v0.5.1.apk`
- 系統需求：Android 8.0（API 26）以上、64 位元 ARM（arm64-v8a）手機。

> **v0.5.1 起使用 release keystore 簽章**（v0.5.0 為 debug 簽章）。若手機上已安裝 v0.5.0，簽章不同將無法覆蓋安裝，請先解除安裝 v0.5.0 再安裝 v0.5.1（對話紀錄會一併清除，請先備份）。之後的版本皆為同一把 release keystore，可直接覆蓋升級。

### 安裝與首次啟動

1. 下載 `InstantEcho-v0.5.1.apk` 到手機，點開安裝（需允許「安裝未知應用程式」）。
2. 首次啟動會顯示「授權條款與免責聲明」（即 `LICENSE.md` 全文）。必須按「同意並繼續」才能使用；按「不同意並離開」會關閉 App。
3. 第一次使用聆聽功能時會要求麥克風權限，請允許。
4. 語音辨識與朗讀使用手機系統服務；若某語言朗讀沒有聲音，請到手機系統設定下載該語言的語音資料。
5. 本地模型檔（`.gguf`）不包含在 APK 內，請自行準備並在 App 內匯入。

### 使用方式

1. **選擇語言**：在上方選擇語言 A 與語言 B（預設繁體中文＋日文），按 `⇄` 可交換。
2. **開始聆聽**：按「🎤 開始聆聽」，講話後停頓約 2.8 秒會自動送出翻譯。
3. **切換模式**：按「輪流模式」／「只聽 語言A」／「只聽 語言B」切換聆聽方式。
   Android 語音辨識一次只能聆聽一種語言，因此沒有「自動偵測語言」。
4. **朗讀**：譯文與原文旁都有 🔊 按鈕；打開「翻譯後直接朗讀」可在每次翻譯完成後自動朗讀。
5. **打字翻譯**：在輸入框輸入文字，按「翻譯」（以目前聆聽語言作為原文，輪流模式下翻譯後會自動換邊）。
6. **對話紀錄**：下方「對話紀錄」保存最近 200 句；每句可個別刪除（按兩次確認）或按「清除紀錄」全部清除（按兩次確認）。
7. **螢幕常亮**：預設開啟，可在設定開關中關閉。

### 翻譯引擎

| 引擎 | 說明 | 是否需要網路 |
|---|---|---|
| 本地模型（`.gguf`） | 以 llama.cpp 在手機 CPU 上推論，模型載入後常駐記憶體，完全離線 | 不需要 |
| 第三方 LLM（OpenAI 相容） | 填寫 Base URL、API Key 與模型名稱，使用遠端 API 翻譯 | 需要 |

#### 推薦的本地模型

- `Hy-MT3-1.8B-Q4_K_M.gguf`
- `HY-MT1.5-1.8B.Q4_K_M.gguf`

模型檔不包含在 App 或本倉庫中。請自行取得與 llama.cpp 相容（GGUF 格式）且具備翻譯能力之模型；不同模型的正確性、速度、記憶體需求與發熱程度會因手機硬體而異。

#### 使用本地模型（完全離線）

1. 引擎選擇「本地模型」。
2. 按「匯入模型檔案」，從手機儲存空間選擇 `.gguf` 檔。匯入時會複製到 App 內部空間（占同等大小空間），原檔可保留或刪除。
3. 按「載入模型」可查看載入耗時；或直接按「測試翻譯（看速度）」，會顯示譯文、翻譯耗時（ms／秒）、每秒 token 數，首次還包含模型載入時間。
4. 之後講話或打字都會使用本地模型翻譯。模型會常駐記憶體，連續使用造成耗電與發熱屬正常現象。
5. 可用「測試翻譯（看速度）」比較不同模型（例如 `Hy-MT3-1.8B-Q4_K_M.gguf` 與 `HY-MT1.5-1.8B.Q4_K_M.gguf`）在你手機上的表現；換模型時重新匯入即可。

#### 使用第三方 LLM（OpenAI 相容）

1. 引擎選擇「第三方 LLM」。
2. 填入 Base URL（例如 NVIDIA NIM：`https://integrate.api.nvidia.com/v1`）與 API Key。
   API Key 只儲存在 App 私人空間、不顯示在畫面；本倉庫與 APK 不包含任何 API Key。
3. 按「搜尋模型」列出可用模型，從下拉選單選擇（或直接輸入模型名稱），按「儲存設定」。
4. 按「測試翻譯（看速度）」查看譯文與回傳耗時，確認可用後即可開始聆聽翻譯。

### 從原始碼建置

本專案不使用 Gradle，需要以下的開發環境：

| 工具 | 版本 | 說明 |
|---|---|---|
| JDK | 17 | `javac`、`keytool` |
| Android SDK platform | android-34 | 提供 `android.jar` |
| Android SDK build-tools | 34.0.0 | aapt2、d8、zipalign、apksigner |
| Android NDK | r26（26.3.11579264） | 編譯 arm64-v8a 原生庫 |
| CMake + Ninja | 3.22.1（SDK 內附） | 原生建置 |
| llama.cpp 原始碼 | commit `96585a55b40f7262bffabb0093e13ed3de24f4e7` | 本地推論引擎（MIT License） |

llama.cpp 完整原始碼約 255 MB，不放在本倉庫內，請自行取得：

```bash
git clone https://github.com/ggml-org/llama.cpp.git
cd llama.cpp
git checkout 96585a55b40f7262bffabb0093e13ed3de24f4e7
```

建置指令：

```bash
git clone https://github.com/aneterw/InstantEcho.git
cd InstantEcho
chmod +x build.sh

export JAVA_HOME=/path/to/jdk17            # 預設 ~/workspace/jdk
export ANDROID_SDK=/path/to/android-sdk    # 預設 ~/workspace/android-sdk
export LLAMA_DIR=/path/to/llama.cpp        # 預設 ~/workspace/llama.cpp
# export OUT=/path/to/output               # APK 輸出目錄，預設 ./out

./build.sh
```

`build.sh` 依序執行：

1. CMake ＋ NDK 將 llama.cpp 與 `cpp/bridge.cpp` 編成 `libtongchuan_llama.so`（arm64-v8a、Release）並 strip。
2. `javac` 編譯 Java，`d8` 轉成 `classes.dex`（min-api 26）。
3. `aapt2 link` 產生 APK 骨架（含 `assets/LICENSE.md`），加入 dex 與 `.so` 後以 `zipalign` 對齊。
4. `apksigner` 簽章並驗證，輸出 APK。

輸出位置：`$OUT/InstantEcho.apk`（未設 `OUT` 時為專案目錄下的 `out/InstantEcho.apk`）。套件名稱維持 `com.qingfeng.tongchuan`，`versionName` 為 `0.5.1`、`versionCode` 為 `6`。簽章優先使用 `KEYSTORE` 環境變數或 `build/release-keystore.jks`（皆不入庫），否則退回 debug 簽章。更詳細的建置與簽章說明請見 [`README-Inside.md`](README-Inside.md)。

### 權限與隱私

| 權限 | 用途 |
|---|---|
| `RECORD_AUDIO` | 麥克風語音辨識 |
| `INTERNET` | 第三方 LLM API 呼叫、搜尋模型 |
| `WAKE_LOCK` | 螢幕常亮相關功能 |

- 本 App 沒有帳號系統、廣告或遙測回傳，不在背景收集個人資料。
- 設定、對話紀錄、API Key 與匯入的模型只儲存在 App 私人空間，移除 App 即會清除。
- 本地模型模式完全離線，翻譯文字不會離開手機。
- 第三方 LLM 模式下，你輸入或辨識出的文字會傳送給你設定的服務提供者，請自行確認該服務的隱私政策。
- 語音辨識與語音朗讀由手機系統服務（例如 Google 語音服務）提供，實際是否在裝置端或雲端處理依手機與系統設定而定。

### 授權與免責聲明

- 本專案採用 [InstantEcho License 1.0（含免責聲明）](LICENSE.md)。安裝、複製或使用本軟體即表示你已閱讀並同意條款；App 首次啟動時會顯示 `LICENSE.md` 全文，**必須按「同意並繼續」才能使用**，否則將關閉 App。
- `LICENSE.md` 已打包在 APK 的 `assets/LICENSE.md` 中；同意紀錄儲存在 App 私人空間，版本更新後會重新請求同意。
- 本 App 之翻譯、語音辨識與語音朗讀結果可能不準確、不完整、延遲或失敗，**不保證正確性**，不應作為專業口譯、醫療、法律、金融、安全或緊急服務之替代品。請勿在涉及生命安全、醫療診斷、法律決策、財務交易、駕駛或緊急救援等情境中單獨依賴本 App 的輸出。
- 本軟體按「現狀」提供，不附任何明示或默示擔保；在最大法律允許範圍內，作者不負任何損害賠償責任。完整條款以 [`LICENSE.md`](LICENSE.md) 為準。

### 開源致謝

InstantEcho 能運作要感謝以下開源專案與工具（各專案著作權歸原作者所有，依其原授權條款使用）：

- **[llama.cpp](https://github.com/ggml-org/llama.cpp)**（ggml-org）— **MIT License**。本專案使用 commit `96585a55b40f7262bffabb0093e13ed3de24f4e7` 作為本地 GGUF 模型推論引擎，並透過 JNI 橋接整合。
- **[ggml](https://github.com/ggml-org/ggml)** — **MIT License**，隨 llama.cpp 使用之張量運算函式庫。
- **Android SDK / NDK / Build-Tools**（Google）— 平台 API、原生工具鏈，以及 aapt2、d8、zipalign、apksigner 等建置打包工具。
- **OpenJDK 17** — GPLv2 with Classpath Exception，提供 `javac` 與 `keytool`。
- **CMake**（BSD-3-Clause）與 **Ninja**（Apache-2.0）— 原生建置工具。
- 也感謝 **Muse 同傳翻譯小工具** 提供介面設計靈感，以及所有參與上述開源專案的貢獻者。

---

## English

[繁體中文](#繁體中文) · [Back to top](#instantecho)

### Introduction

**InstantEcho** is a real-time simultaneous interpretation (speech translation) app for Android. The project was named InstantEcho by Allen on 2026-12-28; the app's display name is InstantEcho, and its interface is inspired by the Muse simultaneous interpretation widget.

Choose two languages (Traditional Chinese + Japanese by default; 12 languages supported), speak into the phone in one language, and the screen shows the translation in large text in the other language, with the original utterance shown below in smaller, dimmer text. You can choose one of two translation engines: a **local `.gguf` model** (inference on the phone via llama.cpp, fully offline) or a **third-party LLM** (OpenAI-compatible API).

This project does not use Gradle. The build pipeline is CMake (NDK) + aapt2 + javac + d8 + zipalign + apksigner, all contained in `build.sh` and run with a single command.

### Features

- **12 languages**: Traditional Chinese, Japanese, English, Korean, Simplified Chinese, French, German, Spanish, Thai, Vietnamese, Indonesian, Russian. Pick language A / language B freely and swap them with one tap.
- **Two listening modes**:
  - **Turn-taking mode**: after each utterance, the app automatically listens to the other language — ideal for a two-person conversation.
  - **Listen to one language only**: fixed to one language for the fastest response.
- **Bilingual stage**: large translation text on top, smaller original text below, each with a 🔊 read-aloud button (tap again to stop).
- **Auto-read after translation**: toggle (off by default) to read the translation aloud automatically.
- **Typed translation**: type text instead of speaking when you prefer not to talk.
- **Conversation history**: automatically keeps the latest 200 utterances; delete individual entries (tap twice to confirm) or clear all.
- **Keep screen on**: toggle (on by default) so you don't have to keep touching the screen during long conversations.
- **Local model (offline)**: import a `.gguf` model and translate entirely on the phone, with no network required.
- **Third-party LLM**: supports OpenAI-compatible APIs (for example NVIDIA NIM), with model search, model selection, and translation speed testing.
- **Speed test**: built-in "Test translation (check speed)" shows the translation, elapsed time, and tokens per second.
- **License acceptance on first launch**: the app bundles `LICENSE.md` and requires you to agree to the license and disclaimer before use.
- **Automatic update prompt**: a small badge next to the title on the home screen shows the latest version when the GitHub repository has a new release; tapping it opens an "Update to the latest version?" confirmation dialog. Confirming downloads the installer from the repository, updates the app, and reopens it; cancelling does nothing (no popup interrupts you on its own).
- **Interface language switch**: the dropdown at the top right switches between Traditional Chinese, Simplified Chinese, English, Japanese, and Spanish (defaults to your phone's language).
- **Thinking blocks hidden automatically**: some reasoning models (such as `Index-Translate-2B.IQ4_XS.gguf`) emit a thinking block before the translation; the app hides it automatically and shows only the translation. Other models and modes are unaffected.

### Download

- Latest version: [**v0.5.1**](https://github.com/aneterw/InstantEcho/releases/tag/v0.5.1)
- All versions: [Releases](https://github.com/aneterw/InstantEcho/releases)
- Installation file: `InstantEcho-v0.5.1.apk`
- Requirements: Android 8.0 (API 26) or later, 64-bit ARM (arm64-v8a) phone.

> **v0.5.1 and later are signed with a release keystore** (v0.5.0 used a debug key). If v0.5.0 is already installed, the different signature prevents an in-place upgrade — uninstall v0.5.0 first, then install v0.5.1 (conversation history is removed with it, so back it up first). All later versions use the same release keystore and upgrade in place.

### Installation and First Launch

1. Download `InstantEcho-v0.5.1.apk` to your phone and open it to install (allow "Install unknown apps" when prompted).
2. On first launch, the app displays the "License & Disclaimer" (the full text of `LICENSE.md`). You must tap "Agree & Continue" to use the app; tapping "Decline & Exit" closes it.
3. When you first use listening, the app requests microphone permission — please allow it.
4. Speech recognition and read-aloud use the phone's system services. If a language has no read-aloud voice, download its voice data in the system settings.
5. Local model files (`.gguf`) are not included in the APK; prepare your own and import it in the app.

### How to Use

1. **Select languages**: choose language A and language B at the top (Traditional Chinese + Japanese by default); tap `⇄` to swap.
2. **Start listening**: tap "🎤 開始聆聽" (Start listening). After you speak and pause for about 2.8 seconds, the utterance is sent for translation automatically.
3. **Switch modes**: tap "輪流模式" (turn-taking mode) / "只聽 語言A" (listen to language A only) / "只聽 語言B" (listen to language B only).
   Android speech recognition can only listen to one language at a time, so there is no automatic language detection.
4. **Read aloud**: both translation and original have a 🔊 button; enable "翻譯後直接朗讀" (auto-read after translation) to speak every translation automatically.
5. **Typed translation**: type in the input box and tap "翻譯" (Translate). The current listening language is used as the source; in turn-taking mode the side switches automatically after translating.
6. **Conversation history**: the "對話紀錄" (History) section at the bottom keeps the latest 200 utterances; delete individual entries (tap twice to confirm) or tap "清除紀錄" (Clear history) to clear all (tap twice to confirm).
7. **Keep screen on**: enabled by default; turn it off in the settings switch.

### Translation Engines

| Engine | Description | Network required |
|---|---|---|
| Local model (`.gguf`) | Inference on the phone's CPU via llama.cpp; the model stays in memory after loading; fully offline | No |
| Third-party LLM (OpenAI-compatible) | Enter Base URL, API Key, and model name; translate through a remote API | Yes |

#### Recommended Local Models

- `Hy-MT3-1.8B-Q4_K_M.gguf`
- `HY-MT1.5-1.8B.Q4_K_M.gguf`

Model files are not included in the app or this repository. Obtain a llama.cpp-compatible (GGUF) model with translation capability yourself. Accuracy, speed, memory usage, and heat generation vary by model and phone hardware.

#### Using a Local Model (Fully Offline)

1. Select "本地模型" (Local model) as the engine.
2. Tap "匯入模型檔案" (Import model file) and pick a `.gguf` file from your phone storage. Importing copies the file into the app's internal storage (using the same amount of space); you may keep or delete the original.
3. Tap "載入模型" (Load model) to see the load time, or tap "測試翻譯（看速度）" (Test translation / check speed) to see the translation, elapsed time (ms / s), and tokens per second — the first run also includes model load time.
4. From then on, speaking or typing is translated locally. The model remains in memory; battery drain and heat during continuous use are normal.
5. Use "測試翻譯（看速度）" to compare models (for example `Hy-MT3-1.8B-Q4_K_M.gguf` vs `HY-MT1.5-1.8B.Q4_K_M.gguf`) on your phone; import a different model to switch.

#### Using a Third-Party LLM (OpenAI-Compatible)

1. Select "第三方 LLM" (Third-party LLM) as the engine.
2. Enter the Base URL (for example NVIDIA NIM: `https://integrate.api.nvidia.com/v1`) and API Key. The API Key is stored only in the app's private storage and is not shown on screen; this repository and APK contain no API keys.
3. Tap "搜尋模型" (Search models) to list available models, choose one from the dropdown (or type a model name directly), and tap "儲存設定" (Save settings).
4. Tap "測試翻譯（看速度）" to check the translation and response time; once it works, start listening and translating.

### Building from Source

This project does not use Gradle. You need the following development environment:

| Tool | Version | Notes |
|---|---|---|
| JDK | 17 | `javac`, `keytool` |
| Android SDK platform | android-34 | provides `android.jar` |
| Android SDK build-tools | 34.0.0 | aapt2, d8, zipalign, apksigner |
| Android NDK | r26 (26.3.11579264) | builds the arm64-v8a native library |
| CMake + Ninja | 3.22.1 (bundled with SDK) | native build |
| llama.cpp source | commit `96585a55b40f7262bffabb0093e13ed3de24f4e7` | local inference engine (MIT License) |

The full llama.cpp source is about 255 MB and is not included in this repository; fetch it yourself:

```bash
git clone https://github.com/ggml-org/llama.cpp.git
cd llama.cpp
git checkout 96585a55b40f7262bffabb0093e13ed3de24f4e7
```

Build commands:

```bash
git clone https://github.com/aneterw/InstantEcho.git
cd InstantEcho
chmod +x build.sh

export JAVA_HOME=/path/to/jdk17            # default ~/workspace/jdk
export ANDROID_SDK=/path/to/android-sdk    # default ~/workspace/android-sdk
export LLAMA_DIR=/path/to/llama.cpp        # default ~/workspace/llama.cpp
# export OUT=/path/to/output               # APK output dir, default ./out

./build.sh
```

`build.sh` does the following in order:

1. CMake + NDK compile llama.cpp and `cpp/bridge.cpp` into `libtongchuan_llama.so` (arm64-v8a, Release) and strip it.
2. `javac` compiles Java; `d8` converts it to `classes.dex` (min-api 26).
3. `aapt2 link` generates the APK skeleton (including `assets/LICENSE.md`); the dex and `.so` are added, then `zipalign` aligns the APK.
4. `apksigner` signs and verifies the APK.

Output: `$OUT/InstantEcho.apk` (or `out/InstantEcho.apk` when `OUT` is not set). The package name remains `com.qingfeng.tongchuan`, with `versionName` `0.5.1` and `versionCode` `6`. Signing prefers the `KEYSTORE` environment variable or `build/release-keystore.jks` (both kept out of git) and falls back to the debug key otherwise. See [`README-Inside.md`](README-Inside.md) for more detailed build and signing notes (in Traditional Chinese).

### Permissions and Privacy

| Permission | Purpose |
|---|---|
| `RECORD_AUDIO` | Microphone speech recognition |
| `INTERNET` | Third-party LLM API calls and model search |
| `WAKE_LOCK` | Screen-keep-on related functionality |

- The app has no accounts, ads, or telemetry, and does not collect personal data in the background.
- Settings, conversation history, API Key, and imported models are stored only in the app's private storage and are removed when the app is uninstalled.
- Local model mode is fully offline; translated text never leaves the phone.
- In third-party LLM mode, text you type or that is recognized is sent to the provider you configure; check that provider's privacy policy yourself.
- Speech recognition and text-to-speech are provided by the phone's system services (for example Google speech services); whether processing happens on-device or in the cloud depends on the phone and system settings.

### License and Disclaimer

- This project is licensed under the [InstantEcho License 1.0 (with Disclaimer)](LICENSE.md). By installing, copying, or using the software, you acknowledge that you have read and agree to the terms. On first launch, the app displays the full text of `LICENSE.md` and **you must tap "Agree & Continue" to use it**; otherwise the app closes.
- `LICENSE.md` is bundled in the APK at `assets/LICENSE.md`; acceptance is stored in the app's private storage, and acceptance is requested again after a version update.
- Translation, speech recognition, and read-aloud results may be inaccurate, incomplete, delayed, or fail, and **correctness is not guaranteed**. The app is not a substitute for professional interpretation, medical, legal, financial, safety, or emergency services. Do not rely solely on its output in situations involving life safety, medical diagnosis, legal decisions, financial transactions, driving, or emergency response.
- The software is provided "AS IS" without warranties of any kind; to the maximum extent permitted by law, the author is not liable for any damages. The full terms in [`LICENSE.md`](LICENSE.md) govern.

### Open-Source Acknowledgements

InstantEcho would not be possible without the following open-source projects and tools (all copyrights remain with their respective authors, and each is used under its original license):

- **[llama.cpp](https://github.com/ggml-org/llama.cpp)** (ggml-org) — **MIT License**. This project uses commit `96585a55b40f7262bffabb0093e13ed3de24f4e7` as its local GGUF inference engine, integrated via a JNI bridge.
- **[ggml](https://github.com/ggml-org/ggml)** — **MIT License**, the tensor library used by llama.cpp.
- **Android SDK / NDK / Build-Tools** (Google) — platform APIs, native toolchain, and build/packaging tools including aapt2, d8, zipalign, and apksigner.
- **OpenJDK 17** — GPLv2 with Classpath Exception, providing `javac` and `keytool`.
- **CMake** (BSD-3-Clause) and **Ninja** (Apache-2.0) — native build tools.
- Thanks also to the **Muse simultaneous interpretation widget (Muse 同傳翻譯小工具)** for interface design inspiration, and to all contributors to the open-source projects above.

---

<p align="center">
  <a href="#繁體中文">繁體中文</a> · <a href="#english">English</a> · <a href="#instantecho">↑ 回到頂部 / Back to top</a>
</p>
