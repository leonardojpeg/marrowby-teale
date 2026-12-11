package com.marrowbyteale.mentor;

/** Which model the mentor talks to (design §17.4). The slice has no Ollama, so it is OpenAI or nothing. */
public enum AiProvider {
    NONE,
    OPENAI
}
