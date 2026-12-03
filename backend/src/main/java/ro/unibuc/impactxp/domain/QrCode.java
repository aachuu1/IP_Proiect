package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "coduri_qr")
@Getter
@Setter
@NoArgsConstructor
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activitate_id", nullable = false)
    private Activity activity;

    @Column(name = "token", nullable = false, unique = true)
    private UUID token;

    @Column(name = "cod_scurt", nullable = false, length = 6)
    private String shortCode;

    @Column(name = "data_generare", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "data_expirare", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "activ", nullable = false)
    private boolean active = true;

    public boolean isValidAt(LocalDateTime moment) {
        return active && moment.isBefore(expiresAt);
    }
}
