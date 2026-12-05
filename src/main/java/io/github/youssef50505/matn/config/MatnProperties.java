package io.github.youssef50505.matn.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings under the {@code matn.*} prefix.
 */
@ConfigurationProperties(prefix = "matn")
public record MatnProperties(Index index) {

    public MatnProperties {
        if (index == null) {
            index = new Index(10000);
        }
    }

    public record Index(int maxDocuments) {

        public Index {
            if (maxDocuments < 1) {
                throw new IllegalArgumentException("matn.index.max-documents must be at least 1");
            }
        }
    }
}
