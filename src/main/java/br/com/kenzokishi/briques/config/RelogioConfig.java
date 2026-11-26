package br.com.kenzokishi.briques.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RelogioConfig {

    // Datas no fuso de Rondônia. Nos testes dá para trocar por um relógio fixo.
    @Bean
    Clock relogio() {
        return Clock.system(ZoneId.of("America/Porto_Velho"));
    }
}
