package org.example.devfolio.config;

import org.springframework.boot.restclient.RestTemplateBuilder;
//import org.springframework.boot.web..RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration class for REST client and HTTP-related beans.
 */
@Configuration
public class RestClientConfig {

    /**
     * Create and configure RestTemplate bean for making HTTP requests.
     *
     * @param builder RestTemplateBuilder for configuring the template
     * @return configured RestTemplate
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .requestFactory(this::clientHttpRequestFactory)
                .build();
    }

    /**
     * Configure client HTTP request factory with timeouts.
     *
     * @return configured ClientHttpRequestFactory
     */
    private ClientHttpRequestFactory clientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 5 seconds in milliseconds
        factory.setReadTimeout(10000);   // 10 seconds in milliseconds
        return factory;
    }
}


