package com.qingfeng.tongchuan;

import java.util.HashMap;
import java.util.Locale;

/** In-app UI localisation: 繁體中文 (default), 简体中文, English, 日本語, Español. */
final class Lang {
    static final String[] UI_CODES = {"zh-TW", "zh-CN", "en", "ja", "es"};
    static final String[] UI_NAMES = {"繁體中文", "简体中文", "English", "日本語", "Español"};

    static final int ZH_TW = 0, ZH_CN = 1, EN = 2, JA = 3, ES = 4;
    static int current = ZH_TW;

    // key = 繁體中文原文, value = {简体中文, English, 日本語, Español}
    private static final HashMap<String, String[]> T = new HashMap<>();

    private static void put(String k, String cn, String en, String ja, String es) {
        T.put(k, new String[]{cn, en, ja, es});
    }

    static {
        // ---- language names ----
        put("繁體中文", "繁体中文", "Traditional Chinese", "繁体字中国語", "Chino tradicional");
        put("日文", "日语", "Japanese", "日本語", "Japonés");
        put("英文", "英语", "English", "英語", "Inglés");
        put("韓文", "韩语", "Korean", "韓国語", "Coreano");
        put("簡體中文", "简体中文", "Simplified Chinese", "簡体字中国語", "Chino simplificado");
        put("法文", "法语", "French", "フランス語", "Francés");
        put("德文", "德语", "German", "ドイツ語", "Alemán");
        put("西班牙文", "西班牙语", "Spanish", "スペイン語", "Español");
        put("泰文", "泰语", "Thai", "タイ語", "Tailandés");
        put("越南文", "越南语", "Vietnamese", "ベトナム語", "Vietnamita");
        put("印尼文", "印尼语", "Indonesian", "インドネシア語", "Indonesio");
        put("俄文", "俄语", "Russian", "ロシア語", "Ruso");

        // ---- license dialog ----
        put("授權條款與免責聲明 / License & Disclaimer",
                "授权条款与免责声明 / License & Disclaimer",
                "License & Disclaimer",
                "ライセンス条項と免責事項 / License & Disclaimer",
                "Licencia y descargo de responsabilidad / License & Disclaimer");
        put("同意並繼續 / Agree & Continue",
                "同意并继续 / Agree & Continue",
                "Agree & Continue",
                "同意して続行 / Agree & Continue",
                "Aceptar y continuar / Agree & Continue");
        put("不同意並離開 / Decline & Exit",
                "不同意并离开 / Decline & Exit",
                "Decline & Exit",
                "同意しないで終了 / Decline & Exit",
                "Rechazar y salir / Decline & Exit");
        put("使用本應用程式前，請閱讀並同意 LICENSE.md 之授權條款與免責聲明。\n\nPlease read and agree to the license terms and disclaimer in LICENSE.md before using this app.",
                "使用本应用前，请阅读并同意 LICENSE.md 中的授权条款与免责声明。\n\nPlease read and agree to the license terms and disclaimer in LICENSE.md before using this app.",
                "Please read and agree to the license terms and disclaimer in LICENSE.md before using this app.",
                "本アプリを使用する前に、LICENSE.md のライセンス条項と免責事項を読んで同意してください。\n\nPlease read and agree to the license terms and disclaimer in LICENSE.md before using this app.",
                "Antes de usar esta app, lee y acepta los términos de licencia y el descargo de responsabilidad de LICENSE.md.\n\nPlease read and agree to the license terms and disclaimer in LICENSE.md before using this app.");

        // ---- main UI ----
        put("譯文會顯示在這裡", "译文会显示在这里", "Translation will appear here", "訳文がここに表示されます", "La traducción aparecerá aquí");
        put("原文顯示在這裡", "原文显示在这里", "Original text will appear here", "原文がここに表示されます", "El texto original aparecerá aquí");
        put("🎤 開始聆聽", "🎤 开始聆听", "🎤 Start listening", "🎤 聞き取り開始", "🎤 Empezar a escuchar");
        put("輪流\n模式", "轮流\n模式", "Turn\nmode", "交互\nモード", "Modo\nturnos");
        put("輪流\n模式✓", "轮流\n模式✓", "Turn\nmode✓", "交互\nモード✓", "Modo\nturnos✓");
        put("只聽\n%s", "只听\n%s", "Listen\n%s", "%s\nのみ", "Escuchar\n%s");
        put("● 聽\n%s", "● 听\n%s", "● Listening\n%s", "● 聞き取り\n%s", "● Escuchando\n%s");
        put("先聽\n%s", "先听\n%s", "Next\n%s", "次に\n%s", "Siguiente\n%s");
        put("打字翻譯（以目前聆聽語言為原文）",
                "打字翻译（以当前聆听语言为原文）",
                "Type to translate (current listening language is the source)",
                "入力翻訳（現在の聞き取り言語が原文）",
                "Traducir texto (el idioma de escucha actual es el origen)");
        put("翻譯", "翻译", "Translate", "翻訳", "Traducir");
        put("翻譯後直接朗讀", "翻译后直接朗读", "Read translation aloud automatically", "翻訳後すぐに読み上げ", "Leer la traducción en voz alta");
        put("螢幕常亮", "屏幕常亮", "Keep screen on", "画面を常に点灯", "Mantener pantalla encendida");
        put("翻譯引擎", "翻译引擎", "Translation engine", "翻訳エンジン", "Motor de traducción");
        put("本地模型", "本地模型", "Local model", "ローカルモデル", "Modelo local");
        put("第三方 LLM", "第三方 LLM", "Third-party LLM", "サードパーティ LLM", "LLM de terceros");
        put("對話紀錄", "对话记录", "Conversation history", "会話履歴", "Historial de conversación");
        put("清除紀錄", "清除记录", "Clear history", "履歴を消去", "Borrar historial");
        put("確定全部清除？", "确定全部清除？", "Clear all?", "すべて消去しますか？", "¿Borrar todo?");
        put("對話紀錄（共 %d 句）", "对话记录（共 %d 句）", "Conversation history (%d entries)", "会話履歴（全 %d 件）", "Historial de conversación (%d frases)");
        put("刪除", "删除", "Delete", "削除", "Borrar");
        put("確定?", "确定?", "Sure?", "削除する？", "¿Seguro?");

        // ---- chips / listening ----
        put("輪流模式｜目前聽：%s（說完停頓後自動換另一邊）",
                "轮流模式｜当前聆听：%s（说完停顿后自动切换另一边）",
                "Turn-taking mode | Listening: %s (switches sides after a pause)",
                "交互モード｜現在の聞き取り：%s（話し終えて間を置くと反対側へ自動切替）",
                "Modo turnos | Escuchando: %s (cambia de lado tras una pausa)");
        put("固定單向模式｜只聽：%s（不會自動換邊）",
                "固定单向模式｜只听：%s（不会自动换边）",
                "One-way mode | Listening only to: %s (will not switch sides)",
                "一方向モード｜聞き取り：%s（自動では切り替わりません）",
                "Modo unidireccional | Solo escuchando: %s (no cambia de lado)");
        put("⏹ 停止聆聽（%s）", "⏹ 停止聆听（%s）", "⏹ Stop listening (%s)", "⏹ 聞き取り停止（%s）", "⏹ Detener escucha (%s)");
        put("🎤 開始聆聽（%s）", "🎤 开始聆听（%s）", "🎤 Start listening (%s)", "🎤 聞き取り開始（%s）", "🎤 Empezar a escuchar (%s)");
        put("聆聽中：%s%s", "聆听中：%s%s", "Listening: %s%s", "聞き取り中：%s%s", "Escuchando: %s%s");
        put("（輪流模式）", "（轮流模式）", " (turn-taking)", "（交互モード）", " (modo turnos)");
        put("（固定單向）", "（固定单向）", " (one-way)", "（一方向）", " (unidireccional)");

        // ---- local model ----
        put("本地模型（.gguf）：匯入後複製到 App 內部空間，翻譯完全在手機上跑，不用網路。",
                "本地模型（.gguf）：导入后复制到 App 内部空间，翻译完全在手机上运行，无需网络。",
                "Local model (.gguf): imported files are copied into app-private storage; translation runs entirely on the phone without network.",
                "ローカルモデル（.gguf）：インポートするとアプリ内部にコピーされ、翻訳はすべてスマホ上で実行されます（ネットワーク不要）。",
                "Modelo local (.gguf): al importarlo se copia al almacenamiento privado de la app; la traducción se ejecuta completamente en el teléfono sin red.");
        put("匯入模型檔案", "导入模型文件", "Import model file", "モデルファイルを読み込む", "Importar archivo de modelo");
        put("載入模型", "加载模型", "Load model", "モデルを読み込む", "Cargar modelo");
        put("模型載入完成，耗時 %d ms", "模型加载完成，耗时 %d ms", "Model loaded in %d ms", "モデル読み込み完了（%d ms）", "Modelo cargado en %d ms");
        put("尚未匯入模型（推薦：Hy-MT3-1.8B-Q4_K_M.gguf 或 HY-MT1.5-1.8B.Q4_K_M.gguf）",
                "尚未导入模型（推荐：Hy-MT3-1.8B-Q4_K_M.gguf 或 HY-MT1.5-1.8B.Q4_K_M.gguf）",
                "No model imported yet (recommended: Hy-MT3-1.8B-Q4_K_M.gguf or HY-MT1.5-1.8B.Q4_K_M.gguf)",
                "モデル未インポート（おすすめ：Hy-MT3-1.8B-Q4_K_M.gguf または HY-MT1.5-1.8B.Q4_K_M.gguf）",
                "Aún no hay modelo importado (recomendado: Hy-MT3-1.8B-Q4_K_M.gguf o HY-MT1.5-1.8B.Q4_K_M.gguf)");
        put("已匯入模型：%s（尚未載入，按「載入模型」或測試翻譯會自動載入）",
                "已导入模型：%s（尚未加载，按“加载模型”或测试翻译会自动加载）",
                "Model imported: %s (not loaded yet; tap \"Load model\" or test translation to load it automatically)",
                "モデルをインポート済み：%s（未読み込み。「モデルを読み込む」または翻訳テストで自動読み込み）",
                "Modelo importado: %s (aún no cargado; pulsa \"Cargar modelo\" o probar traducción para cargarlo)");
        put("測試翻譯（看速度）", "测试翻译（看速度）", "Test translation (check speed)", "翻訳テスト（速度確認）", "Probar traducción (ver velocidad)");
        put("測試中…", "测试中…", "Testing…", "テスト中…", "Probando…");
        put("譯文：%s\n%s，總耗時 %d ms", "译文：%s\n%s，总耗时 %d ms", "Translation: %s\n%s, total time %d ms", "訳文：%s\n%s、合計 %d ms", "Traducción: %s\n%s, tiempo total %d ms");
        put("測試失敗：%s", "测试失败：%s", "Test failed: %s", "テスト失敗：%s", "Prueba fallida: %s");
        put("模型載入中…", "模型加载中…", "Loading model…", "モデル読み込み中…", "Cargando modelo…");
        put("已載入：%s（載入耗時 %d ms）", "已加载：%s（加载耗时 %d ms）", "Loaded: %s (load time %d ms)", "読み込み済み：%s（読み込み時間 %d ms）", "Cargado: %s (tiempo de carga %d ms)");
        put("尚未匯入模型，請先按「匯入模型檔案」",
                "尚未导入模型，请先按“导入模型文件”",
                "No model imported yet; please tap \"Import model file\" first",
                "モデルがまだインポートされていません。「モデルファイルを読み込む」を先に押してください",
                "Aún no hay modelo importado; pulsa primero \"Importar archivo de modelo\"");
        put("本地引擎錯誤：%s", "本地引擎错误：%s", "Local engine error: %s", "ローカルエンジンエラー：%s", "Error del motor local: %s");
        put("本地模型翻譯耗時 %d ms（%s 秒），%s tok/s",
                "本地模型翻译耗时 %d ms（%s 秒），%s tok/s",
                "Local model translation: %d ms (%s s), %s tok/s",
                "ローカルモデル翻訳時間 %d ms（%s 秒）、%s tok/s",
                "Traducción con modelo local: %d ms (%s s), %s tok/s");
        put("，模型載入 %d ms", "，模型加载 %d ms", ", model load %d ms", "、モデル読み込み %d ms", ", carga del modelo %d ms");
        put("本地推論錯誤：%s", "本地推理错误：%s", "Local inference error: %s", "ローカル推論エラー：%s", "Error de inferencia local: %s");
        put("匯入中：%s（複製到 App 內部空間，大檔案需要一點時間）",
                "导入中：%s（复制到 App 内部空间，大文件需要一点时间）",
                "Importing: %s (copying to app-private storage; large files may take a while)",
                "インポート中：%s（アプリ内部へコピー中。大きいファイルは時間がかかります）",
                "Importando: %s (copiando al almacenamiento privado; los archivos grandes tardan un poco)");
        put("檔案搬移失敗", "文件移动失败", "Failed to move file", "ファイルの移動に失敗しました", "Error al mover el archivo");
        put("已匯入：%s（%s MB），按「載入模型」或「測試翻譯」開始",
                "已导入：%s（%s MB），按“加载模型”或“测试翻译”开始",
                "Imported: %s (%s MB); tap \"Load model\" or \"Test translation\" to start",
                "インポート済み：%s（%s MB）。「モデルを読み込む」または「翻訳テスト」を押して開始",
                "Importado: %s (%s MB); pulsa \"Cargar modelo\" o \"Probar traducción\" para empezar");
        put("匯入失敗：%s", "导入失败：%s", "Import failed: %s", "インポート失敗：%s", "Error de importación: %s");

        // ---- third-party LLM ----
        put("第三方 LLM（OpenAI 相容）：填 Base URL 與 API Key，搜尋模型後選擇，再測試翻譯看回傳時間。Key 只存在 App 私人空間、不顯示。",
                "第三方 LLM（OpenAI 兼容）：填写 Base URL 与 API Key，搜索模型后选择，再测试翻译查看响应时间。Key 只存储在 App 私人空间，不显示。",
                "Third-party LLM (OpenAI-compatible): enter Base URL and API Key, search and pick a model, then test translation to check response time. The key is stored only in app-private storage and is not displayed.",
                "サードパーティ LLM（OpenAI 互換）：Base URL と API Key を入力し、モデルを検索して選択後、翻訳テストで応答時間を確認します。Key はアプリ内部にのみ保存され、画面には表示されません。",
                "LLM de terceros (compatible con OpenAI): introduce Base URL y API Key, busca y elige un modelo y prueba la traducción para ver el tiempo de respuesta. La clave solo se guarda en el almacenamiento privado de la app y no se muestra.");
        put("Base URL，例如 https://integrate.api.nvidia.com/v1",
                "Base URL，例如 https://integrate.api.nvidia.com/v1",
                "Base URL, e.g. https://integrate.api.nvidia.com/v1",
                "Base URL（例：https://integrate.api.nvidia.com/v1）",
                "Base URL, p. ej. https://integrate.api.nvidia.com/v1");
        put("搜尋模型", "搜索模型", "Search models", "モデルを検索", "Buscar modelos");
        put("儲存設定", "保存设置", "Save settings", "設定を保存", "Guardar ajustes");
        put("已儲存", "已保存", "Saved", "保存しました", "Guardado");
        put("模型名稱（搜尋後選擇，或直接輸入）",
                "模型名称（搜索后选择，或直接输入）",
                "Model name (choose after search, or type directly)",
                "モデル名（検索後に選択、または直接入力）",
                "Nombre del modelo (elige tras buscar o escríbelo)");
        put("搜尋模型中…", "搜索模型中…", "Searching models…", "モデルを検索中…", "Buscando modelos…");
        put("譯文：%s\n%s", "译文：%s\n%s", "Translation: %s\n%s", "訳文：%s\n%s", "Traducción: %s\n%s");
        put("找到 %d 個模型（%d ms），請在上方下拉選單選擇",
                "找到 %d 个模型（%d ms），请在上方下拉菜单选择",
                "Found %d models (%d ms); choose one from the dropdown above",
                "%d 個のモデルが見つかりました（%d ms）。上のドロップダウンから選択してください",
                "Se encontraron %d modelos (%d ms); elige uno en la lista superior");
        put("搜尋失敗：%s", "搜索失败：%s", "Search failed: %s", "検索失敗：%s", "Error de búsqueda: %s");
        put("請先填 Base URL", "请先填写 Base URL", "Please enter Base URL first", "先に Base URL を入力してください", "Introduce primero el Base URL");
        put("請先在第三方 LLM 設定填 Base URL",
                "请先在第三方 LLM 设置填写 Base URL",
                "Enter Base URL in Third-party LLM settings first",
                "サードパーティ LLM の設定で Base URL を先に入力してください",
                "Introduce primero el Base URL en los ajustes de LLM de terceros");
        put("請先搜尋並選擇模型", "请先搜索并选择模型", "Search and select a model first", "先にモデルを検索して選択してください", "Busca y selecciona primero un modelo");
        put("模型沒有回傳譯文", "模型没有返回译文", "The model returned no translation", "モデルから訳文が返りませんでした", "El modelo no devolvió ninguna traducción");
        put("第三方 LLM 回傳耗時 %d ms（%s 秒）",
                "第三方 LLM 返回耗时 %d ms（%s 秒）",
                "Third-party LLM response time: %d ms (%s s)",
                "サードパーティ LLM 応答時間 %d ms（%s 秒）",
                "Tiempo de respuesta del LLM de terceros: %d ms (%s s)");
        put("第三方 LLM 失敗：%s", "第三方 LLM 失败：%s", "Third-party LLM failed: %s", "サードパーティ LLM 失敗：%s", "Error del LLM de terceros: %s");

        // ---- translation / speech ----
        put("翻譯中…", "翻译中…", "Translating…", "翻訳中…", "Traduciendo…");
        put("翻譯失敗", "翻译失败", "Translation failed", "翻訳失敗", "Error de traducción");
        put("語音朗讀尚未就緒", "语音朗读尚未就绪", "Text-to-speech is not ready yet", "音声読み上げの準備ができていません", "La síntesis de voz aún no está lista");
        put("手機缺少%s語音，請到系統設定下載",
                "手机缺少%s语音，请到系统设置下载",
                "The phone is missing %s voice data; please download it in system settings",
                "スマホに%sの音声データがありません。システム設定からダウンロードしてください",
                "El teléfono no tiene la voz de %s; descárgala en los ajustes del sistema");
        put("此裝置沒有語音辨識服務", "此设备没有语音识别服务", "No speech recognition service available on this device", "この端末には音声認識サービスがありません", "Este dispositivo no tiene servicio de reconocimiento de voz");
        put("沒有麥克風權限", "没有麦克风权限", "Microphone permission is missing", "マイクの権限がありません", "Falta el permiso de micrófono");
        put("收到句子，停頓 %s 秒後確認說完（可繼續說）",
                "收到句子，停顿 %s 秒后确认说完（可继续说话）",
                "Sentence received; confirming after a %s s pause (you can keep speaking)",
                "文を認識しました。%s 秒の間隔後に確定します（続けて話せます）",
                "Frase recibida; se confirmará tras una pausa de %s s (puedes seguir hablando)");
        put("需要麥克風權限才能聆聽", "需要麦克风权限才能聆听", "Microphone permission is required for listening", "聞き取りにはマイクの権限が必要です", "Se necesita permiso de micrófono para escuchar");

        // ---- native bridge error messages (mapped in Java) ----
        put("模型載入失敗，檔案可能損壞或不是 .gguf 格式",
                "模型加载失败，文件可能损坏或不是 .gguf 格式",
                "Failed to load model: the file may be corrupted or not a .gguf file",
                "モデルの読み込みに失敗しました。ファイルが破損しているか、.gguf 形式ではありません",
                "No se pudo cargar el modelo: el archivo puede estar dañado o no ser un .gguf");
        put("模型上下文建立失敗（記憶體不足？）",
                "模型上下文创建失败（内存不足？）",
                "Failed to create model context (out of memory?)",
                "モデルコンテキストの作成に失敗しました（メモリ不足？）",
                "No se pudo crear el contexto del modelo (¿memoria insuficiente?)");
        put("本地模型尚未載入", "本地模型尚未加载", "Local model is not loaded yet", "ローカルモデルがまだ読み込まれていません", "El modelo local aún no está cargado");
        put("提示詞處理失敗", "提示词处理失败", "Failed to process the prompt", "プロンプトの処理に失敗しました", "Error al procesar el prompt");
        put("推論失敗（記憶體不足？）", "推理失败（内存不足？）", "Inference failed (out of memory?)", "推論に失敗しました（メモリ不足？）", "Error de inferencia (¿memoria insuficiente?)");
        put("模型沒有輸出譯文", "模型没有输出译文", "The model produced no translation", "モデルが訳文を出力しませんでした", "El modelo no generó ninguna traducción");

        // ---- auto update ----
        put("可升級 v%s", "可升级 v%s", "Update v%s", "更新 v%s", "Actualizar v%s");
        put("是否要升級到最新版本？", "是否要升级到最新版本？", "Update to the latest version?", "最新バージョンにアップデートしますか？", "¿Actualizar a la última versión?");
        put("最新版本：v%s\n目前版本：v%s\n\n將從 GitHub 下載安裝檔並更新，並重新開啟 APP。",
                "最新版本：v%s\n当前版本：v%s\n\n将从 GitHub 下载安装文件并更新，并重新打开 APP。",
                "Latest version: v%s\nCurrent version: v%s\n\nDownload the installer from GitHub, update, and reopen the app.",
                "最新バージョン：v%s\n現在のバージョン：v%s\n\nGitHub からインストールファイルをダウンロードして更新し、アプリを再度開きます。",
                "Última versión: v%s\nVersión actual: v%s\n\nSe descargará el instalador desde GitHub, se actualizará y se volverá a abrir la app.");
        put("確認", "确认", "Confirm", "確認", "Confirmar");
        put("取消", "取消", "Cancel", "キャンセル", "Cancelar");
        put("請允許「安裝未知應用程式」後再點擊升級",
                "请允许“安装未知应用”后再点击升级",
                "Please allow \"Install unknown apps\" and then tap update again",
                "「不明なアプリのインストール」を許可してから、もう一度更新をタップしてください",
                "Permite \"Instalar apps desconocidas\" y vuelve a pulsar actualizar");
        put("下載最新版本安裝檔", "下载最新版本安装文件", "Download the latest installer", "最新バージョンのインストールファイルをダウンロード", "Descargar el instalador de la última versión");
        put("下載更新中…", "下载更新中…", "Downloading update…", "更新をダウンロード中…", "Descargando actualización…");
        put("安裝更新中…", "安装更新中…", "Installing update…", "更新をインストール中…", "Instalando actualización…");
        put("更新下載失敗", "更新下载失败", "Update download failed", "更新のダウンロードに失敗しました", "Error al descargar la actualización");
        put("更新失敗：%s", "更新失败：%s", "Update failed: %s", "更新に失敗しました：%s", "Error de actualización: %s");
        put("已下載更新，請依系統提示安裝", "已下载更新，请按系统提示安装", "Update downloaded; follow the system prompt to install", "更新をダウンロードしました。画面の案内に従ってインストールしてください", "Actualización descargada; sigue las indicaciones del sistema para instalarla");
    }

    private Lang() {}

    static void set(String code) {
        current = indexOf(code);
    }

    static int indexOf(String code) {
        if (code != null) {
            for (int i = 0; i < UI_CODES.length; i++) if (UI_CODES[i].equals(code)) return i;
        }
        return ZH_TW;
    }

    static String code(int index) {
        if (index < 0 || index >= UI_CODES.length) return UI_CODES[0];
        return UI_CODES[index];
    }

    static String detectCode() {
        Locale l = Locale.getDefault();
        String lang = l.getLanguage() == null ? "" : l.getLanguage();
        String country = l.getCountry() == null ? "" : l.getCountry();
        if ("zh".equals(lang)) {
            if ("CN".equals(country) || "SG".equals(country) || "MY".equals(country)
                    || "Hans".equals(l.getScript())) return "zh-CN";
            return "zh-TW";
        }
        if ("ja".equals(lang)) return "ja";
        if ("es".equals(lang)) return "es";
        if ("en".equals(lang)) return "en";
        return "zh-TW";
    }

    static String t(String key) {
        if (key == null || current == ZH_TW) return key;
        String[] v = T.get(key);
        if (v == null) return key;
        return v[current - 1];
    }

    static String f(String key, Object... args) {
        return String.format(Locale.ROOT, t(key), args);
    }
}
