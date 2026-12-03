package ro.unibuc.impactxp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Cors cors, Qr qr, Attendance attendance, Seed seed) {

    public record Jwt(String secret, long expirationMinutes) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Qr(long ttlSeconds) {
    }

    public record Attendance(long minDurationMinutes, long scheduleToleranceMinutes) {
    }

    public record Seed(boolean demoData) {
    }
}
