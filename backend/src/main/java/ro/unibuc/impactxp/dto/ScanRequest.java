package ro.unibuc.impactxp.dto;

// textul citit din QR sau codul scurt de 6 caractere scris de mana
public record ScanRequest(String token, String shortCode) {
}
