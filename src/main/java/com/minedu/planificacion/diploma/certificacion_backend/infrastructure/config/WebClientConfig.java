package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

        @SuppressWarnings("null")
        @Bean("diplomaWebClient")
        WebClient diplomaWebClient(@Value("${api.servicio.diploma.url}") String apiServicioDiplomaUrl) {
                return WebClient.builder()
                                .baseUrl(apiServicioDiplomaUrl)
                                .defaultHeader("Content-Type", "application/json")
                                .defaultHeader("Accept", "application/json")
                                // .defaultHeader("Authorization", "Bearer " + token)
                                .build();
        }

        @Bean
        @Primary
        WebClient webClient() {
                final int bufferSize = 8 * 1024 * 1024; // 8Mb buffer aumentado para requests grandes

                final ExchangeStrategies strategies = ExchangeStrategies.builder()
                                .codecs(codecs -> codecs
                                                .defaultCodecs()
                                                .maxInMemorySize(bufferSize))
                                .build();

                return WebClient.builder()
                                .exchangeStrategies(strategies)
                                .build();
        }
}
