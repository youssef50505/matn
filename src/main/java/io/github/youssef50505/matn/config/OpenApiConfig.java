package io.github.youssef50505.matn.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI matnOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Matn API")
                .version("1.0.0")
                .description("""
                        Arabic text normalization, tokenization and search over an in-memory index.

                        Normalization is the core idea: the same Arabic word is written with or without
                        harakat, with an alef that carries a hamza or without it, with a ta marbuta or a
                        ha. Matn maps all of those spellings to one canonical form before it compares
                        anything, so search works on the words as people actually type them.
                        """)
                .contact(new Contact().name("Youssef Hassan").url("https://github.com/youssef50505"))
                .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .servers(List.of(new Server().url("/").description("This instance")));
    }
}
