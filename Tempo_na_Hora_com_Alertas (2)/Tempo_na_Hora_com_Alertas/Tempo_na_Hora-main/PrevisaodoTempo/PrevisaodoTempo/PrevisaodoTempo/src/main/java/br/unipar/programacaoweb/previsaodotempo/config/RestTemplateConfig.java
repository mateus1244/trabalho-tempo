package br.unipar.programacaoweb.previsaodotempo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate() {
        // configurações adicionais, como timeouts, interceptors, etc.
        return new RestTemplate();
    }
}
