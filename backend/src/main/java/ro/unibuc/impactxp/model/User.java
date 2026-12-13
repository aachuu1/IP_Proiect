package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "utilizatori")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String email;

    @Column(name = "parola_hash")
    private String passwordHash;

    @Column(name = "nume")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol")
    private Role role = Role.VOLUNTAR;

    @Column(name = "xp_total")
    private int xpTotal;

    @Column(name = "nivel")
    private int level;

    @Column(name = "acord_gdpr")
    private boolean gdprConsent;

    @Column(name = "activ")
    private boolean active = true;

    @Column(name = "data_creare")
    private LocalDateTime createdAt;

    // insignele obtinute (tabela utilizatori_insigne, data se pune automat in baza de date)
    @ManyToMany
    @JoinTable(name = "utilizatori_insigne",
            joinColumns = @JoinColumn(name = "utilizator_id"),
            inverseJoinColumns = @JoinColumn(name = "insigna_id"))
    private Set<Badge> badges = new HashSet<>();
}
