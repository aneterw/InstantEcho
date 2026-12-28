// JNI bridge to official ggml-org/llama.cpp for on-device .gguf translation.
// Allen consented 2026-12-28 to compiling llama.cpp into this app.
#include <jni.h>
#include <android/log.h>
#include <string>
#include <vector>
#include <mutex>
#include <chrono>
#include <cctype>
#include <cstring>
#include "llama.h"

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "TongChuanLlama", __VA_ARGS__)

static std::mutex g_mu;
static llama_model * g_model = nullptr;
static llama_context * g_ctx = nullptr;
static bool g_backend_init = false;
static std::string g_last_error;

static std::string jstr(JNIEnv * env, jstring s) {
    if (!s) return "";
    const char * c = env->GetStringUTFChars(s, nullptr);
    std::string r = c ? c : "";
    if (c) env->ReleaseStringUTFChars(s, c);
    return r;
}
static jstring mkstr(JNIEnv * env, const std::string & s) {
    return env->NewStringUTF(s.c_str());
}

// Strip leading reasoning-model thinking blocks so users see only the translation.
static std::string strip_leading_think(const std::string & in) {
    std::string cur = in;
    size_t pos = 0;
    std::string openTag = std::string(1, '<') + "think";
    std::string closeTag = std::string(1, '<') + "/think";
    while (true) {
        size_t j = pos;
        while (j < cur.size() && std::isspace((unsigned char) cur[j])) j++;
        if (cur.compare(j, openTag.size(), openTag) == 0) {
            size_t openEnd = cur.find('>', j);
            if (openEnd == std::string::npos) return "";
            size_t close = cur.find(closeTag, openEnd + 1);
            if (close == std::string::npos) return "";
            size_t closeEnd = cur.find('>', close);
            if (closeEnd == std::string::npos) return "";
            pos = closeEnd + 1;
            continue;
        }
        if (cur.compare(j, closeTag.size(), closeTag) == 0) {
            size_t closeEnd = cur.find('>', j);
            if (closeEnd == std::string::npos) return "";
            pos = closeEnd + 1;
            continue;
        }
        break;
    }
    return cur.substr(pos);
}

extern "C" {

// Returns load time in ms, or -1 on failure (see nativeLastError).
JNIEXPORT jlong JNICALL
Java_com_qingfeng_tongchuan_LlamaBridge_nativeLoad(JNIEnv * env, jclass, jstring jpath, jint nThreads) {
    std::lock_guard<std::mutex> lock(g_mu);
    std::string path = jstr(env, jpath);
    auto t0 = std::chrono::steady_clock::now();
    if (!g_backend_init) { llama_backend_init(); g_backend_init = true; }
    if (g_ctx) { llama_free(g_ctx); g_ctx = nullptr; }
    if (g_model) { llama_model_free(g_model); g_model = nullptr; }

    llama_model_params mp = llama_model_default_params();
    mp.n_gpu_layers = 0; // CPU only: predictable on phones
    g_model = llama_model_load_from_file(path.c_str(), mp);
    if (!g_model) { g_last_error = "模型載入失敗，檔案可能損壞或不是 .gguf 格式"; return -1; }

    llama_context_params cp = llama_context_default_params();
    cp.n_ctx = 2048;
    cp.n_batch = 512;
    cp.n_threads = nThreads > 0 ? nThreads : 4;
    cp.n_threads_batch = cp.n_threads;
    g_ctx = llama_init_from_model(g_model, cp);
    if (!g_ctx) {
        g_last_error = "模型上下文建立失敗（記憶體不足？）";
        llama_model_free(g_model); g_model = nullptr;
        return -1;
    }
    auto t1 = std::chrono::steady_clock::now();
    long ms = (long) std::chrono::duration_cast<std::chrono::milliseconds>(t1 - t0).count();
    LOGI("model loaded in %ld ms", ms);
    return (jlong) ms;
}

JNIEXPORT jboolean JNICALL
Java_com_qingfeng_tongchuan_LlamaBridge_nativeIsLoaded(JNIEnv *, jclass) {
    std::lock_guard<std::mutex> lock(g_mu);
    return (g_model && g_ctx) ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_qingfeng_tongchuan_LlamaBridge_nativeUnload(JNIEnv *, jclass) {
    std::lock_guard<std::mutex> lock(g_mu);
    if (g_ctx) { llama_free(g_ctx); g_ctx = nullptr; }
    if (g_model) { llama_model_free(g_model); g_model = nullptr; }
}

JNIEXPORT jstring JNICALL
Java_com_qingfeng_tongchuan_LlamaBridge_nativeLastError(JNIEnv * env, jclass) {
    return mkstr(env, g_last_error);
}

// Translate one utterance. Returns "elapsedMs\ttokPerSec\t<translation>" or "ERR\t<message>".
JNIEXPORT jstring JNICALL
Java_com_qingfeng_tongchuan_LlamaBridge_nativeTranslate(
        JNIEnv * env, jclass, jstring jtext, jstring jsrcName, jstring jtgtName) {
    std::lock_guard<std::mutex> lock(g_mu);
    if (!g_model || !g_ctx) return mkstr(env, "ERR\t本地模型尚未載入");
    std::string text = jstr(env, jtext);
    std::string src = jstr(env, jsrcName);
    std::string tgt = jstr(env, jtgtName);
    auto t0 = std::chrono::steady_clock::now();

    std::string sys = "You are a professional simultaneous interpreter. Translate the user's "
        + src + " utterance into " + tgt + ". Output ONLY the translation, no explanation, no quotes.";
    std::string user = text;

    // Build prompt with the model's own chat template when available.
    std::string prompt;
    const char * tmpl = llama_model_chat_template(g_model, nullptr);
    if (tmpl) {
        llama_chat_message msgs[2] = {{"system", sys.c_str()}, {"user", user.c_str()}};
        int need = llama_chat_apply_template(tmpl, msgs, 2, true, nullptr, 0);
        if (need > 0) {
            std::vector<char> buf(need + 1);
            int got = llama_chat_apply_template(tmpl, msgs, 2, true, buf.data(), (int) buf.size());
            if (got > 0) prompt.assign(buf.data(), got);
        }
    }
    if (prompt.empty()) prompt = sys + "\n\n" + user + "\n";

    const llama_vocab * vocab = llama_model_get_vocab(g_model);
    int n_prompt = -llama_tokenize(vocab, prompt.c_str(), (int) prompt.size(), nullptr, 0, true, true);
    if (n_prompt <= 0) return mkstr(env, "ERR\t提示詞處理失敗");
    std::vector<llama_token> tokens(n_prompt);
    if (llama_tokenize(vocab, prompt.c_str(), (int) prompt.size(), tokens.data(), n_prompt, true, true) < 0)
        return mkstr(env, "ERR\t提示詞處理失敗");

    llama_memory_clear(llama_get_memory(g_ctx), true);

    llama_sampler * smpl = llama_sampler_chain_init(llama_sampler_chain_default_params());
    llama_sampler_chain_add(smpl, llama_sampler_init_greedy());

    const int max_new = 256;
    std::string out;
    int generated = 0;
    llama_batch batch = llama_batch_get_one(tokens.data(), (int) tokens.size());
    llama_token new_token = 0;
    for (int i = 0; i < (int) tokens.size() + max_new; i++) {
        if (llama_decode(g_ctx, batch) != 0) {
            llama_sampler_free(smpl);
            return mkstr(env, "ERR\t推論失敗（記憶體不足？）");
        }
        new_token = llama_sampler_sample(smpl, g_ctx, -1);
        if (llama_vocab_is_eog(vocab, new_token)) break;
        char piece[256];
        int n = llama_token_to_piece(vocab, new_token, piece, sizeof(piece), 0, false);
        if (n > 0) out.append(piece, n);
        generated++;
        batch = llama_batch_get_one(&new_token, 1);
    }
    llama_sampler_free(smpl);

    auto t1 = std::chrono::steady_clock::now();
    double sec = std::chrono::duration_cast<std::chrono::milliseconds>(t1 - t0).count() / 1000.0;
    long ms = (long) (sec * 1000);
    double tps = sec > 0 ? generated / sec : 0;

    // Strip leading reasoning-model thinking blocks, then trim whitespace.
    std::string cleaned = strip_leading_think(out);
    size_t a = cleaned.find_first_not_of(" \t\r\n");
    size_t b = cleaned.find_last_not_of(" \t\r\n");
    std::string clean = (a == std::string::npos) ? "" : cleaned.substr(a, b - a + 1);
    if (clean.empty()) return mkstr(env, "ERR\t模型沒有輸出譯文");
    char head[64];
    snprintf(head, sizeof(head), "%ld\t%.1f\t", ms, tps);
    return mkstr(env, std::string(head) + clean);
}

} // extern "C"
