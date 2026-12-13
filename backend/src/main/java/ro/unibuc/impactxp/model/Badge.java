package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

// insigna Bronz/Argint/Aur pe o cauza; Explorer nu are cauza
@Entity
@Table(name = "insigne")
@Getter
@Setter
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "cauza_id")
    private Cause cause;

    @Column(name = "nume")
    private String name;

    @Column(name = "descriere")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "treapta")
    private BadgeTier tier;

    @Column(name = "prag_ore")
    private BigDecimal thresholdHours;
}
