package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

// organizatia studenteasca + cererea de cont de organizator
@Entity
@Table(name = "organizatii")
@Getter
@Setter
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "utilizator_id")
    private User user;

    @Column(name = "nume")
    private String name;

    @Column(name = "descriere")
    private String description;

    @Column(name = "dovada_apartenenta")
    private String membershipProof;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_aprobare")
    private OrganizationStatus status = OrganizationStatus.IN_ASTEPTARE;

    @Column(name = "data_cerere")
    private LocalDateTime requestedAt;
}
