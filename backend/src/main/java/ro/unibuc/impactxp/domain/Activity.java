package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "activitati")
@Getter
@Setter
@NoArgsConstructor
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizatie_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cauza_id", nullable = false)
    private Cause cause;

    @Column(name = "titlu", nullable = false)
    private String title;

    @Column(name = "descriere", nullable = false)
    private String description;

    @Column(name = "data_start", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "data_sfarsit", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "locatie", nullable = false)
    private String location;

    @Column(name = "nr_locuri", nullable = false)
    private int seats;

    @Column(name = "cerinte")
    private String requirements;

    @Column(name = "contact")
    private String contact;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ActivityStatus status = ActivityStatus.CIORNA;

    @Column(name = "data_creare", nullable = false)
    private LocalDateTime createdAt;

    /** Activitatea e "in desfasurare" cand e publicata si momentul curent e in interval (cu toleranta). */
    public boolean isInProgress(LocalDateTime now, long toleranceMinutes) {
        return status == ActivityStatus.PUBLICATA
                && !now.isBefore(startAt.minusMinutes(toleranceMinutes))
                && !now.isAfter(endAt.plusMinutes(toleranceMinutes));
    }
}
