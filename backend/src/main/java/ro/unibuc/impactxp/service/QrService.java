package ro.unibuc.impactxp.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.dto.QrDto;
import ro.unibuc.impactxp.exception.ApiException;
import ro.unibuc.impactxp.model.Activity;
import ro.unibuc.impactxp.model.QrCode;
import ro.unibuc.impactxp.repository.QrCodeRepository;
import ro.unibuc.impactxp.security.AuthUser;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Random;
import java.util.UUID;

@Service
public class QrService {

    // fara 0/O si 1/I/L ca sa nu se confunde cand codul e scris de mana
    private static final String CHARACTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private final QrCodeRepository qrCodeRepository;
    private final ActivityService activityService;
    private final AuditService auditService;
    private final Random random = new Random();

    @Value("${qr.ttl-seconds}")
    private long ttlSeconds;

    public QrService(QrCodeRepository qrCodeRepository, ActivityService activityService, AuditService auditService) {
        this.qrCodeRepository = qrCodeRepository;
        this.activityService = activityService;
        this.auditService = auditService;
    }

    @Transactional
    public QrDto generate(AuthUser auth, Integer activityId) {
        Activity activity = activityService.getOwnActivity(auth, activityId);
        checkInProgress(activity);
        QrCode qr = createNewCode(activity);
        auditService.log(auth.id(), "GENERARE_QR", "ACTIVITATE", activityId, "cod scurt " + qr.getShortCode());
        return toDto(qr);
    }

    // frontend-ul cere codul curent la 5 secunde; daca expira in curand facem altul
    @Transactional
    public QrDto getCurrent(AuthUser auth, Integer activityId) {
        Activity activity = activityService.getOwnActivity(auth, activityId);
        QrCode qr = qrCodeRepository.findFirstByActivityIdAndActiveTrueOrderByGeneratedAtDesc(activityId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Codul QR nu a fost generat inca."));

        if (!LocalDateTime.now().plusSeconds(5).isBefore(qr.getExpiresAt())) {
            checkInProgress(activity);
            qr = createNewCode(activity);
        }
        return toDto(qr);
    }

    @Transactional
    public void stop(AuthUser auth, Integer activityId) {
        activityService.getOwnActivity(auth, activityId);
        deactivateCodes(activityId);
        auditService.log(auth.id(), "OPRIRE_QR", "ACTIVITATE", activityId, null);
    }

    private QrCode createNewCode(Activity activity) {
        // codul vechi nu mai e valid din momentul in care apare unul nou
        deactivateCodes(activity.getId());

        LocalDateTime now = LocalDateTime.now();
        QrCode qr = new QrCode();
        qr.setActivity(activity);
        qr.setToken(UUID.randomUUID());
        qr.setShortCode(randomShortCode());
        qr.setGeneratedAt(now);
        qr.setExpiresAt(now.plusSeconds(ttlSeconds));
        qr.setActive(true);
        return qrCodeRepository.save(qr);
    }

    private void deactivateCodes(Integer activityId) {
        for (QrCode old : qrCodeRepository.findByActivityIdAndActiveTrue(activityId)) {
            old.setActive(false);
        }
    }

    private void checkInProgress(Activity activity) {
        if (!activity.isInProgress(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Codul QR se poate genera doar cat timp activitatea este in desfasurare.");
        }
    }

    private String randomShortCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    // imaginea QR o facem pe server cu ZXing si o trimitem ca base64
    private String qrImage(String text) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 360, 360);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Nu s-a putut genera imaginea QR", e);
        }
    }

    private QrDto toDto(QrCode qr) {
        return new QrDto(qr.getActivity().getId(), qr.getToken(), qr.getShortCode(), qr.getGeneratedAt(),
                qr.getExpiresAt(), ttlSeconds, qrImage(qr.getToken().toString()));
    }
}
