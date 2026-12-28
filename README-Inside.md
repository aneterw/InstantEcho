# InstantEcho（同傳翻譯）Android App — 原始碼

Allen 於 2026-12-28 將同傳翻譯專案命名為 InstantEcho，App 顯示名稱為 InstantEcho；介面比照 Muse 同傳翻譯小工具。選兩種語言（預設繁體中文＋日文，共 12 種），
講其中一種，大字顯示另一種語言的翻譯，下方隔一段距離用較小、較暗的字顯示原文。
翻譯引擎二選一：**本地 .gguf 模型**（llama.cpp 推論，完全離線）或 **第三方 LLM**（OpenAI 相容 API）。

本專案不使用 Gradle，建置流程是 CMake（NDK）＋ aapt2 ＋ javac ＋ d8 ＋ zipalign ＋ apksigner，
全部寫在 `build.sh` 裡，一條指令完成。

## 專案結構

```
InstantEcho/
├── README.md                  ← 對外說明（中文在前、英文在後，可切換語言）
├── README-Inside.md           ← 本檔案（建置與內部說明）
├── LICENSE.md                 ← 授權條款與免責聲明（首次啟動需同意，打包進 APK assets）
├── AndroidManifest.xml        ← App 宣告（package com.qingfeng.tongchuan 維持不變可覆蓋升級，versionName 0.5.1／versionCode 6，minSdk 26，targetSdk 34）
├── build.sh                   ← 一鍵建置腳本（原生庫 + Java + 打包 + 簽章）
├── java/com/qingfeng/tongchuan/
│   ├── MainActivity.java      ← 全部 UI 與邏輯（雙語顯示、語音辨識、TTS、歷史、設定、第三方 LLM）
│   └── LlamaBridge.java       ← JNI 介面宣告（載入模型、翻譯、釋放）
└── cpp/
    ├── CMakeLists.txt         ← 原生建置設定（把 llama.cpp 編成靜態庫再連結）
    └── bridge.cpp             ← JNI bridge（呼叫 llama.cpp 做本地推論）
```

建置時產生的 `build/`、`build-native/`、`out/` 是產物，不在原始碼包內，可隨時刪除重建。

## 前置需求

| 工具 | 版本 | 說明 |
|---|---|---|
| JDK | 17 | `javac`、`keytool` |
| Android SDK platform | android-34 | 提供 `android.jar` |
| Android SDK build-tools | 34.0.0 | aapt2、d8、zipalign、apksigner |
| Android NDK | r26（26.3.11579264） | 編譯 arm64-v8a 原生庫 |
| CMake + Ninja | 3.22.1（SDK 內附） | `sdkmanager "cmake;3.22.1"` |
| llama.cpp 原始碼 | 見下 | 本地模型推論引擎 |
| zip | 系統內建 | 打包 classes.dex 與 .so |

用 Android Studio 的 SDK Manager 或 `sdkmanager` 安裝 SDK 元件：

```bash
sdkmanager "platforms;android-34" "build-tools;34.0.0" "ndk;26.3.11579264" "cmake;3.22.1"
```

## 取得 llama.cpp 原始碼（未包在本壓縮檔內）

llama.cpp 完整原始碼約 255 MB，太大不放進原始碼包，請自行從官方倉庫取得。
本 App 建置時使用的版本是官方 ggml-org/llama.cpp 的 commit
`96585a55b40f7262bffabb0093e13ed3de24f4e7`（2026-12-27），授權為 MIT（倉庫根目錄 `LICENSE`）。

```bash
git clone https://github.com/ggml-org/llama.cpp.git
cd llama.cpp
git checkout 96585a55b40f7262bffabb0093e13ed3de24f4e7
```

放置位置（二選一）：

1. **預設位置**：`~/workspace/llama.cpp`，且本專案放在 `~/workspace/goals/android-app/app-src/`
   （`cpp/CMakeLists.txt` 預設往上四層找 `llama.cpp`，`build.sh` 註解亦同）。
2. **任意位置**：建置時用環境變數指定，例如 `LLAMA_DIR=/path/to/llama.cpp ./build.sh`。

## 建置步驟

```bash
cd InstantEcho
chmod +x build.sh

# 依你的環境設定（不設定時 build.sh 用下列預設值）
export JAVA_HOME=/path/to/jdk17            # 預設 ~/workspace/jdk，不存在則用系統 java
export ANDROID_SDK=/path/to/android-sdk    # 預設 ~/workspace/android-sdk
export LLAMA_DIR=/path/to/llama.cpp        # 預設見上一節
# export OUT=/path/to/output               # APK 輸出目錄，預設 ./out

./build.sh
```

`build.sh` 依序做四件事：

1. CMake + NDK 把 llama.cpp 與 `cpp/bridge.cpp` 編成 `libtongchuan_llama.so`（arm64-v8a、Release），並 strip。
2. `javac` 編譯 Java，`d8` 轉成 `classes.dex`（min-api 26）。
3. `aapt2 link` 產生 APK 骨架（把 `LICENSE.md` 複製到 `build/assets/LICENSE.md` 並用 `-A build/assets` 打包進 APK），塞入 dex 與 .so，`zipalign` 對齊。
4. `apksigner` 簽章並驗證，輸出 APK。

**輸出位置**：`$OUT/InstantEcho.apk`（未設 `OUT` 時為專案目錄下的 `out/InstantEcho.apk`）。

### 簽章說明

**v0.5.1 起正式發布皆用 release keystore 簽章**：build.sh 依序尋找 `KEYSTORE` 環境變數（搭配 `KEYSTORE_PASS`／`KEY_ALIAS`／`KEY_PASS`）、`build/release-keystore.jks`；兩者都沒有時才退回 debug 簽章（在 `build/debug.keystore` 自動產生，密碼 `android`，alias `androiddebugkey`）。
keystore 與密碼一律不入庫（`build/` 已在 `.gitignore`）。v0.5.1 使用的金鑰 alias 為 `goyoutubetv`。
套件名稱維持 `com.qingfeng.tongchuan` 不變，改名 InstantEcho 只是顯示名稱，同簽章的版本覆蓋安裝會保留設定與紀錄。
注意：v0.5.0 為 debug 簽章，與 release 簽章不同，安裝 v0.5.1 前必須先解除安裝 v0.5.0（紀錄會一併清除）；v0.5.1 之後的版本簽章相同，可直接覆蓋升級。

## 安裝到手機

1. 把 `InstantEcho.apk`（正式版檔名 `InstantEcho-v0.5.1.apk`）傳到手機，點開安裝（需允許「安裝未知應用程式」）。
2. 系統需求：Android 8.0（API 26）以上、64 位元 ARM（arm64-v8a）手機。
3. 第一次啟動會顯示 `LICENSE.md` 授權條款與免責聲明，必須按「同意並繼續」才能使用；按「不同意並離開」會關閉 App。
4. 第一次按「開始聆聽」會要求麥克風權限，請允許。語音辨識與朗讀使用手機系統服務，
   若某語言朗讀沒聲音，請到手機設定下載該語言的語音資料。

## 使用

- **輪流模式**：講完一句自動換聽另一種語言，適合兩人對話。
- **只聽某語言**：固定聽一種，速度最快。（Android 語音辨識一次只能聽一種語言，
  所以沒有小工具的「自動偵測」。）
- 譯文與原文旁都有 🔊 朗讀按鍵（再按一次停止）；「翻譯後直接朗讀」開關預設關閉。
- 「螢幕常亮」開關預設開啟。對話紀錄可個別刪除（按兩次確認）或全部清除，也可打字翻譯。

## 翻譯引擎（二選一）

### 1. 本地模型（不用網路）

1. 引擎選「本地模型」，按「匯入模型檔案」，選手機裡的 .gguf 檔
   （推薦：`Hy-MT3-1.8B-Q4_K_M.gguf` 或 `HY-MT1.5-1.8B.Q4_K_M.gguf`）。
   匯入時會複製到 App 內部空間（占同等大小空間），原檔可自行保留或刪除。
   模型檔不包含在原始碼包內，請用自己手機裡的檔案。
2. 按「載入模型」看載入耗時，或直接按「測試翻譯（看速度）」：
   會顯示譯文、翻譯耗時（ms／秒）、每秒 token 數，首次還含模型載入時間。
   用這個比較 `Hy-MT3-1.8B-Q4_K_M.gguf` 與 `HY-MT1.5-1.8B.Q4_K_M.gguf` 哪個在你的手機上表現較好（換模型重新匯入即可）。
3. 之後講話或打字都用本地模型翻譯，完全離線。模型常駐記憶體，連續使用會耗電發熱屬正常。

### 2. 第三方 LLM（OpenAI 相容）

1. 引擎選「第三方 LLM」，填 Base URL（例如 NVIDIA NIM：`https://integrate.api.nvidia.com/v1`）
   與 API Key（只存在 App 私人空間、不顯示在畫面；原始碼包內不含任何 API Key）。
2. 按「搜尋模型」列出模型，下拉選擇（或直接輸入模型名稱），按「儲存設定」。
3. 按「測試翻譯（看速度）」看譯文與回傳耗時，確認可用後即可講話翻譯。

## 說明與限制

- 本地推論引擎為官方 ggml-org/llama.cpp（MIT 授權），CPU 推論，僅 arm64-v8a。
- 本 APK 在建置環境完成編譯與簽章驗證，但沒有實體手機可測：
  本地模型實際速度、辨識與朗讀效果，請在手機上實測一次。
