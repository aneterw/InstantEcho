# InstantEcho 授權條款與免責聲明

**版本 1.0 ｜ 生效日期：2026-12-28**

本文件適用於 InstantEcho（以下稱「本軟體」）之原始碼、二進位安裝檔（APK）、文件及相關資源。著作權人：aneterw（以下稱「本專案作者」）。本軟體包含第三方開源元件，各元件依其原授權條款提供（見文末「第三方元件」）。

## 1. 必須同意才能使用

安裝、複製、執行、修改、散布或以任何方式使用本軟體，即表示你已閱讀、理解並同意本條款全部內容。若你不同意，請勿安裝或使用本軟體。

本軟體之安裝包（APK）內含本文件；首次啟動時會顯示本條款，必須明確選擇「同意並繼續」才能使用，選擇「不同意並離開」將結束應用程式。未經同意者不得使用本軟體。

## 2. 授權範圍

在遵守本條款的前提下，本專案作者授予你非專屬、免權利金、全球性之權利：

- 使用、複製、修改、合併、發布、散布、再授權及銷售本軟體及其衍生作品，無論個人或商業用途。
- 散布本軟體或其衍生作品時，必須保留本授權條款、著作權聲明及免責聲明；修改後散布時須註明已修改，並附上本條款。
- 不得移除或更改本授權條款與免責聲明；不得以本專案作者名義為你的產品或服務背書；不得將本軟體用於違法或侵害他人權益之用途。
- 第三方開源元件（例如 llama.cpp）依其原授權條款（MIT License）提供，本條款不限制你在該等授權下享有的權利。

## 3. 免責聲明

本軟體係按「現狀」（AS IS）及「現有」（AS AVAILABLE）提供，不附任何明示或默示之擔保，包括但不限於可商用性、特定目的適用性、正確性、完整性、不侵權、可用性、安全性及不間斷運作之擔保。

- 本軟體之翻譯、語音辨識、語音朗讀與模型推論結果可能不準確、不完整、延遲、中斷或失敗，不保證任何語言對之正確性或可用性。
- 本軟體不屬於專業口譯、醫療、法律、金融、安全或緊急服務之替代品。請勿在涉及生命安全、醫療診斷、法律決策、財務交易、交通駕駛或緊急救援等情境中單獨依賴本軟體之輸出。
- 本地模型之品質、速度、記憶體需求與裝置相容性取決於你選用的 .gguf 模型及手機硬體；第三方 LLM 之可用性、內容與資料處理取決於你設定之服務提供者。
- 語音辨識與文字轉語音可能使用手機系統或第三方服務，相關資料處理依該等服務之政策；第三方 LLM 模式下，你輸入或辨識出的文字會傳送給你設定之服務提供者。
- 使用本軟體可能造成裝置發熱、耗電或儲存空間占用，均屬正常現象，使用者應自行評估。

## 4. 責任限制

在法律允許之最大範圍內，本專案作者對於任何直接、間接、附隨、特殊、懲罰性或後果性損害（包括但不限於資料遺失、裝置損壞、業務中斷、翻譯錯誤、第三方服務費用、API 費用或利潤損失）均不負責任，不論其基於契約、侵權或其他法律理論，亦不論是否已被告知該等損害之可能性。

若法律不允許完全排除責任，本專案作者之總責任以你為本軟體實際支付之金額為上限；若你係免費取得本軟體，則該上限為新臺幣 0 元。本條款不排除或限制依強制法律不得排除或限制之權利。

## 5. 終止

若你違反本條款，本授權自動終止；你應立即停止使用本軟體並刪除所有副本（包括安裝檔與衍生作品）。第 3、4、6 條於終止後仍繼續有效。

## 6. 其他條款

- 若本條款任何部分被認定無效或不可執行，其餘條款仍具完整效力。
- 本條款之解釋與適用，以中華民國（臺灣）法律為準據法，並以臺灣臺北地方法院為第一審管轄法院。
- 本文件以繁體中文及英文並列；如中英文版本有歧異，以繁體中文版本為準。
- 本專案作者得隨時更新本文件；更新後之版本將隨新版本軟體發布，並於首次啟動時重新請求同意。

## 7. 第三方元件與開源致謝

本軟體使用了以下開源元件與工具，特此致謝；各元件之著作權歸其原作者所有，並依其原本授權條款使用：

- **llama.cpp**（ggml-org/llama.cpp）— MIT License，<https://github.com/ggml-org/llama.cpp>。本專案編譯之版本為 commit `96585a55b40f7262bffabb0093e13ed3de24f4e7`。
- **ggml** — 隨 llama.cpp 使用之張量函式庫（MIT License）。
- **Android SDK / NDK / Build-Tools**（Google）— 平台 API、原生工具鏈與建置工具（aapt2、d8、zipalign、apksigner）。
- **OpenJDK 17** — GPLv2 with Classpath Exception。
- **CMake**（BSD-3-Clause）與 **Ninja**（Apache-2.0）— 原生建置工具。

介面設計靈感來自 Muse 同傳翻譯小工具，特此致謝。

---

# InstantEcho License & Disclaimer

**Version 1.0 | Effective date: 2026-12-28**

This document applies to InstantEcho (the "Software"), including its source code, binary installation package (APK), documentation, and related resources. Copyright holder: aneterw (the "Author"). The Software includes third-party open-source components, each provided under its own license (see "Third-Party Components" below).

## 1. Acceptance Required to Use

By installing, copying, executing, modifying, distributing, or otherwise using the Software, you acknowledge that you have read, understood, and agree to all terms of this document. If you do not agree, do not install or use the Software.

This document is bundled inside the installation package (APK). On first launch, the Software displays these terms; you must explicitly choose "Agree & Continue" to use it, and choosing "Decline & Exit" closes the application. The Software may not be used without acceptance.

## 2. License Grant

Subject to the terms of this document, the Author grants you a non-exclusive, royalty-free, worldwide license to:

- Use, copy, modify, merge, publish, distribute, sublicense, and sell copies of the Software and its derivative works, for personal or commercial purposes.
- When distributing the Software or derivative works, retain this license, copyright notice, and disclaimer; if you modified the Software, indicate that you made changes and include this document.
- You may not remove or alter this license or disclaimer; you may not use the Author's name to imply endorsement of your product or service; you may not use the Software for unlawful purposes or to infringe the rights of others.
- Third-party open-source components (for example, llama.cpp) are provided under their original licenses (MIT License), and this document does not limit the rights you have under those licenses.

## 3. Disclaimer of Warranty

The Software is provided "AS IS" and "AS AVAILABLE", without warranties of any kind, express or implied, including but not limited to merchantability, fitness for a particular purpose, accuracy, completeness, non-infringement, availability, security, or uninterrupted operation.

- Translation, speech recognition, text-to-speech, and model inference results may be inaccurate, incomplete, delayed, interrupted, or fail, and no specific language pair is guaranteed to be correct or available.
- The Software is not a substitute for professional interpretation, medical, legal, financial, safety, or emergency services. Do not rely solely on the Software's output in situations involving life safety, medical diagnosis, legal decisions, financial transactions, driving, or emergency response.
- The quality, speed, memory requirements, and device compatibility of local models depend on the .gguf model you choose and your phone's hardware; the availability, content, and data processing of third-party LLMs depend on the provider you configure.
- Speech recognition and text-to-speech may use system or third-party services, and data processing is governed by those services' policies. In third-party LLM mode, text you type or that is recognized is sent to the provider you configure.
- Use of the Software may cause device heating, battery drain, or storage consumption, which is normal; you should assess these risks yourself.

## 4. Limitation of Liability

To the maximum extent permitted by law, the Author shall not be liable for any direct, indirect, incidental, special, punitive, or consequential damages (including but not limited to loss of data, device damage, business interruption, translation errors, third-party service fees, API fees, or lost profits), whether based on contract, tort, or any other legal theory, and whether or not advised of the possibility of such damages.

If applicable law does not allow full exclusion of liability, the Author's total liability shall be limited to the amount you actually paid for the Software; if you obtained the Software free of charge, that limit is NT$0. Nothing in this document excludes or limits rights that cannot be excluded or limited under mandatory law.

## 5. Termination

If you breach these terms, your license terminates automatically; you must immediately stop using the Software and delete all copies (including installation packages and derivative works). Sections 3, 4, and 6 survive termination.

## 6. Miscellaneous

- If any part of these terms is held invalid or unenforceable, the remaining terms remain in full force and effect.
- These terms are governed by the laws of the Republic of China (Taiwan), and the Taiwan Taipei District Court shall have jurisdiction as the court of first instance.
- This document is presented in Traditional Chinese and English; in case of any discrepancy, the Traditional Chinese version prevails.
- The Author may update this document from time to time; updated versions will be released with new versions of the Software, and acceptance will be requested again on first launch.

## 7. Third-Party Components & Open-Source Acknowledgements

The Software uses the following open-source components and tools. We gratefully acknowledge them; all copyrights remain with their respective authors, and they are used under their original licenses:

- **llama.cpp** (ggml-org/llama.cpp) — MIT License, <https://github.com/ggml-org/llama.cpp>. The version compiled for this project is commit `96585a55b40f7262bffabb0093e13ed3de24f4e7`.
- **ggml** — tensor library used with llama.cpp (MIT License).
- **Android SDK / NDK / Build-Tools** (Google) — platform APIs, native toolchain, and build tools (aapt2, d8, zipalign, apksigner).
- **OpenJDK 17** — GPLv2 with Classpath Exception.
- **CMake** (BSD-3-Clause) and **Ninja** (Apache-2.0) — native build tools.

Interface design was inspired by the Muse simultaneous interpretation widget (Muse 同傳翻譯小工具). With thanks.
