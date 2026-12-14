package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "coduri_qr")
@Getter
@Setter
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "activitate_id")
    private Activity activity;

    private UUID token;

    @Column(name = "cod_scurt")
    private String shortCode;

    @Column(name = "data_generare")
    private LocalDateTime generatedAt;

    @Column(name = "data_expirare")
    private LocalDateTime expiresAt;

    @Column(name = "activ")
    private boolean active = true;

    public boolean isValidAt(LocalDateTime moment) {
        return active && moment.isBefore(expiresAt);
    }
}
