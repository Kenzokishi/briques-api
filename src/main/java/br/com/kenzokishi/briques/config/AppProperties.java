package br.com.kenzokishi.briques.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String usuario,
        String senha,
        String jwtSegredo,
        int jwtValidadeHoras,
        int diasParado) {

    public AppProperties {
        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException("Defina APP_SENHA");
        }
        if (jwtSegredo == null || jwtSegredo.length() < 32) {
            throw new IllegalStateException("APP_JWT_SEGREDO precisa ter pelo menos 32 caracteres");
        }
    }
}
