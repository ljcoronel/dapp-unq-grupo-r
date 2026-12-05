package com.dappunq.config;

import com.dappunq.service.ApiKeyService;
import com.dappunq.service.SuperuserInitializationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class AppCommandConfig {

    private static final Logger log = LoggerFactory.getLogger(AppCommandConfig.class);

    @Bean
    @ConditionalOnProperty(name = "app.command", havingValue = "rotate-scraping-api-key")
    public ApplicationRunner rotateScrapingApiKeyCommand(ApiKeyService apiKeyService) {
        return _ -> {
            try {
                String result = apiKeyService.rotateScrapingApiKey();
                log.info("Scraping API key rotada exitosamente: {}", result);
            } catch (Exception ex) {
                log.error("Error: no se pudo rotar la API key de scraping. Detalle: {}", describeFailure(ex), ex);
                System.exit(1);
            }

        };
    }

    @Bean
    @Order(0)
    public ApplicationRunner initializeSuperuserCommand(SuperuserInitializationService service) {
        return _ -> service.initializeSuperuser();
    }

    private String describeFailure(Throwable failure) {
        StringBuilder details = new StringBuilder(failure.getClass().getSimpleName());
        if (failure.getMessage() != null && !failure.getMessage().isBlank()) {
            details.append(": ").append(failure.getMessage());
        }

        Throwable cause = failure.getCause();
        while (cause != null) {
            details.append(" | causa: ").append(cause.getClass().getSimpleName());
            if (cause.getMessage() != null && !cause.getMessage().isBlank()) {
                details.append(": ").append(cause.getMessage());
            }
            cause = cause.getCause();
        }
        return details.toString();
    }
}
