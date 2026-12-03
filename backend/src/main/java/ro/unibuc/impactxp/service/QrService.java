package ro.unibuc.impactxp.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.config.AppProperties;
import ro.unibuc.impactxp.domain.Activity;
import ro.unibuc.impactxp.domain.QrCode;
import ro.unibuc.impactxp.dto.QrDtos.QrResponse;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.repository.QrCodeRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Algoritmul de generare a token-ului QR (Raport proiectare 3.1.1):
 * token UUID v4 cu TTL 60s, invalidarea token-ului anterior, regenerare automata
 * (frontend-ul organizatorului face polling la 5 secunde) si cod scurt de 6 caractere (3.1.5).
 */
@Service
public class QrService {

    /** Intervalul de polling al frontend-ului; token-ul se reinnoieste inainte sa expire pe ecran. */
    static final long POLL_INTERVAL_SECONDS = 5;

    /** Fara caractere usor de confundat (0/O, 1/I/L). */
    private static final char[] SHORT_CODE_ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789".toCharArray();

    private final QrCodeRepository qrCodeRepository;
    private final OrganizerAccess organizerAccess;
    private final QrImageService qrImageService;
    private final AuditService auditService;
    private final AppProperties props;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public QrService(QrCodeRepository qrCodeRepository, OrganizerAccess organizerAccess,
                     QrImageService qrImageService, AuditService auditService, AppProperties props, Clock clock) {
        this.qrCodeRepository = qrCodeRepository;
        this.organizerAccess = organizerAccess;
        this.qrImageService = qrImageService;
        this.auditService = auditService;
        this.props = props;
        this.clock = clock;
    }

    /** POST /api/activities/{id}/qr/generate - pasii (3)-(6) din 3.1.1. */
    @Transactional
    public QrResponse generate(AuthUser auth, Integer activityId) {
        Activity activity = organizerAccess.requireOwnActivity(auth, activityId);
        requireInProgress(activity);
        QrCode qr = issue(activity);
        auditService.log(auth.id(), "GENERARE_QR", "ACTIVITATE", activityId, "cod scurt " + qr.getShortCode());
        return toResponse(qr);
    }

    /**
     * GET /api/activities/{id}/qr/current - apelat prin polling la 5 secunde.
     * Daca token-ul curent expira inainte de urmatorul poll, se emite automat unul nou.
     */
    @Transactional
    public QrResponse current(AuthUser auth, Integer activityId) {
        Activity activity = organizerAccess.requireOwnActivity(auth, activityId);
        QrCode qr = qrCodeRepository.findFirstByActivityIdAndActiveTrueOrderByGeneratedAtDesc(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QR_NOT_STARTED",
                        "Codul QR nu a fost generat inca pentru aceasta activitate."));
        LocalDateTime now = LocalDateTime.now(clock);
        if (!now.plusSeconds(POLL_INTERVAL_SECONDS).isBefore(qr.getExpiresAt())) {
            requireInProgress(activity);
            qr = issue(activity);
        }
        return toResponse(qr);
    }

    /** Opreste afisarea codului: niciun token al activitatii nu mai e valid. */
    @Transactional
    public void stop(AuthUser auth, Integer activityId) {
        organizerAccess.requireOwnActivity(auth, activityId);
        qrCodeRepository.deactivateAllForActivity(activityId);
        auditService.log(auth.id(), "OPRIRE_QR", "ACTIVITATE", activityId, null);
    }

    /**
     * Valideaza un token scanat sau un cod scurt introdus manual (aceeasi logica, 3.1.5).
     * Arunca eroare specifica daca e invalid sau expirat.
     */
    @Transactional(readOnly = true)
    public QrCode resolveValid(String token, String shortCode) {
        LocalDateTime now = LocalDateTime.now(clock);
        Optional<QrCode> found;
        if (token != null && !token.isBlank()) {
            found = parseUuid(token.trim()).flatMap(qrCodeRepository::findByToken);
        } else if (shortCode != null && !shortCode.isBlank()) {
            String code = shortCode.trim().toUpperCase(Locale.ROOT);
            found = qrCodeRepository.findByShortCodeAndActiveTrue(code).stream()
                    .filter(q -> q.isValidAt(now))
                    .findFirst();
        } else {
            throw ApiException.badRequest("CODE_REQUIRED", "Scaneaza codul QR sau introdu codul scurt.");
        }
        QrCode qr = found.orElseThrow(() -> ApiException.badRequest("INVALID_CODE", "Codul nu este valid."));
        if (!qr.isValidAt(now)) {
            throw ApiException.badRequest("EXPIRED_CODE",
                    "Codul a expirat. Scaneaza codul afisat acum pe ecranul organizatorului.");
        }
        return qr;
    }

    private QrCode issue(Activity activity) {
        qrCodeRepository.deactivateAllForActivity(activity.getId());
        LocalDateTime now = LocalDateTime.now(clock);
        QrCode qr = new QrCode();
        qr.setActivity(activity);
        qr.setToken(UUID.randomUUID()); // UUID v4
        qr.setShortCode(uniqueShortCode(now));
        qr.setGeneratedAt(now);
        qr.setExpiresAt(now.plusSeconds(props.qr().ttlSeconds()));
        qr.setActive(true);
        return qrCodeRepository.save(qr);
    }

    private String uniqueShortCode(LocalDateTime now) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String code = randomShortCode();
            boolean taken = qrCodeRepository.findByShortCodeAndActiveTrue(code).stream().anyMatch(q -> q.isValidAt(now));
            if (!taken) {
                return code;
            }
        }
        throw new IllegalStateException("Nu s-a putut genera un cod scurt unic");
    }

    private String randomShortCode() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(SHORT_CODE_ALPHABET[random.nextInt(SHORT_CODE_ALPHABET.length)]);
        }
        return sb.toString();
    }

    private void requireInProgress(Activity activity) {
        long tolerance = props.attendance().scheduleToleranceMinutes();
        if (!activity.isInProgress(LocalDateTime.now(clock), tolerance)) {
            throw ApiException.conflict("NOT_IN_PROGRESS",
                    "Codul QR se poate genera doar pentru o activitate publicata, in desfasurare "
                            + "(intre ora de inceput si cea de sfarsit, cu o toleranta de " + tolerance + " minute).");
        }
    }

    private QrResponse toResponse(QrCode qr) {
        return new QrResponse(qr.getActivity().getId(), qr.getToken(), qr.getShortCode(), qr.getGeneratedAt(),
                qr.getExpiresAt(), props.qr().ttlSeconds(), qrImageService.toPngDataUrl(qr.getToken().toString()));
    }

    private static Optional<UUID> parseUuid(String value) {
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
