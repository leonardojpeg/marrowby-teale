package com.marrowbyteale.mentor;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * The mentor's chat memory and the start-up check of design §17.4: choosing OpenAI without a key is a configuration
 * error that stops the start with a clear message, instead of a mentor that fails on every message.
 */
@Configuration
public class MentorConfig {

    /** The last 20 messages per player and lesson, held in the JVM only in the slice (no JPA repository yet). */
    static final int MEMORY_WINDOW = 20;

    public MentorConfig(AiProperties properties, Environment environment) {
        if (properties.provider() == AiProvider.OPENAI
                && !StringUtils.hasText(environment.getProperty("spring.ai.openai.api-key"))) {
            throw new IllegalStateException("MARROWBYTEALE_AI_PROVIDER is openai but OPENAI_API_KEY is empty. "
                    + "Set the key in the environment or .env, or set MARROWBYTEALE_AI_PROVIDER=none.");
        }
    }

    // ChatMemory and MessageWindowChatMemory are deprecated for removal in Spring AI 3.0; 2.1.x is the locked line.
    @Bean
    @SuppressWarnings("removal")
    ChatMemory mentorChatMemory() {
        return MessageWindowChatMemory.builder().maxMessages(MEMORY_WINDOW).build();
    }
}
