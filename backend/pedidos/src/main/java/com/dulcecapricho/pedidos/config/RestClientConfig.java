package com.dulcecapricho.pedidos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient carritoRestClient(@Value("${servicios.carrito.url}") String carritoBaseUrl) {
        return RestClient.builder()
                .baseUrl(carritoBaseUrl)
                .build();
    }
}
