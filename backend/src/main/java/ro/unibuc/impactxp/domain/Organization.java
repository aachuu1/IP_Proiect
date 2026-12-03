package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Cererea de cont organizator si organizatia studenteasca asociata. */
@Entity
@Table(name = "organizatii")
@Getter
@Setter
@NoArgsConstructor
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilizator_id", nullable = false, unique = true)
    private User user;

    @Column(name = "nume", nullable = false)
    private String name;

    @Column(name = "descriere")
    private String description;

    @Column(name = "dovada_apartenenta", nullable = false)
    private String membershipProof;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_aprobare", nullable = false)
    private OrganizationStatus status = OrganizationStatus.IN_ASTEPTARE;

    @Column(name = "data_cerere", nullable = false)
    private LocalDateTime requestedAt;
}
