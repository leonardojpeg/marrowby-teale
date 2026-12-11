package com.marrowbyteale.mentor;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * {@code marrowbyteale.ai.*} (design §17.4). The same environment variable also sets {@code spring.ai.model.chat},
 * so with {@link AiProvider#NONE} no chat model bean exists and the mentor is unavailable (D196).
 */
@ConfigurationProperties("marrowbyteale.ai")
public record AiProperties(AiProvider provider) {

    public AiProperties {
        if (provider == null) {
            provider = AiProvider.NONE;
        }
    }
}
