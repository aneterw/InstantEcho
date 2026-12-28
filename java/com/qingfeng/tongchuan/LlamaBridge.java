package com.qingfeng.tongchuan;

/** JNI bridge to llama.cpp (official ggml-org source) for local .gguf models. */
public final class LlamaBridge {
    static { System.loadLibrary("tongchuan_llama"); }
    private LlamaBridge() {}
    /** @return load time ms, or -1 on failure. */
    public static native long nativeLoad(String path, int nThreads);
    public static native boolean nativeIsLoaded();
    public static native void nativeUnload();
    public static native String nativeLastError();
    /** @return "elapsedMs\ttokPerSec\ttranslation" or "ERR\tmessage". */
    public static native String nativeTranslate(String text, String srcName, String tgtName);
}
