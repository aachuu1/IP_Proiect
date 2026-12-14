package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "activitati")
@Getter
@Setter
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "organizatie_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "cauza_id")
    private Cause cause;

    @Column(name = "titlu")
    private String title;

    @Column(name = "descriere")
    private String description;

    @Column(name = "data_start")
    private LocalDateTime startAt;

    @Column(name = "data_sfarsit")
    private LocalDateTime endAt;

    @Column(name = "locatie")
    private String location;

    @Column(name = "nr_locuri")
    private int seats;

    @Column(name = "cerinte")
    private String requirements;

    private String contact;

    @Enumerated(EnumType.STRING)
    private ActivityStatus status = ActivityStatus.CIORNA;

    @Column(name = "data_creare")
    private LocalDateTime createdAt;

    // e in desfasurare daca e publicata si suntem in intervalul ei (cu o ora toleranta)
    public boolean isInProgress(LocalDateTime now) {
        if (status != ActivityStatus.PUBLICATA) {
            return false;
        }
        return !now.isBefore(startAt.minusHours(1)) && !now.isAfter(endAt.plusHours(1));
    }
}
