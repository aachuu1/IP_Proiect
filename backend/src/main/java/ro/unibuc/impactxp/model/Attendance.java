package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

// prezenta unui voluntar la o activitate (o singura prezenta pentru fiecare inscriere)
@Entity
@Table(name = "prezente")
@Getter
@Setter
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "inscriere_id")
    private Enrollment enrollment;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;

    @Column(name = "ore_confirmate")
    private BigDecimal confirmedHours;

    @Column(name = "confirmat")
    private boolean confirmed;

    @Column(name = "data_confirmare")
    private LocalDateTime confirmedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "tip_inregistrare")
    private RegistrationType registrationType;

    @Enumerated(EnumType.STRING)
    private AttendanceStatus status = AttendanceStatus.IN_CURS;

    @Column(name = "xp_acordat")
    private int xpAwarded;

    public long getDurationMinutes() {
        if (checkInTime == null || checkOutTime == null) {
            return 0;
        }
        return Duration.between(checkInTime, checkOutTime).toMinutes();
    }

    // durata in ore cu 2 zecimale, sau null daca nu a facut check-out
    public BigDecimal getDurationHours() {
        if (checkInTime == null || checkOutTime == null) {
            return null;
        }
        return BigDecimal.valueOf(getDurationMinutes()).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }
}
