package ro.unibuc.impactxp.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

// hours e optional: daca lipseste se folosesc orele calculate din check-in/check-out
public record ConfirmRequest(
        @DecimalMin(value = "0.25", message = "Orele confirmate trebuie sa fie cel putin 0.25.")
        @DecimalMax(value = "24", message = "Orele confirmate pot fi maxim 24.")
        BigDecimal hours
) {
}
