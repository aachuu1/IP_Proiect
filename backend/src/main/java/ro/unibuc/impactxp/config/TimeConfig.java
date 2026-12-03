package ro.unibuc.impactxp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Toate timestamp-urile sunt luate de pe server (SP08), in fusul orar Europe/Bucharest. */
@Configuration
public class TimeConfig {

    public static final ZoneId ZONE = ZoneId.of("Europe/Bucharest");

    @Bean
    public Clock clock() {
        return Clock.system(ZONE);
    }
}
