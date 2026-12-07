package ro.unibuc.impactxp.exception;

import org.springframework.http.HttpStatus;

// eroare cu mesaj pentru utilizator si codul HTTP care se trimite inapoi
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
