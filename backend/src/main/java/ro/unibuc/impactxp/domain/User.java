package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "utilizatori")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "parola_hash", nullable = false)
    private String passwordHash;

    @Column(name = "nume", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false)
    private Role role = Role.VOLUNTAR;

    @Column(name = "xp_total", nullable = false)
    private int xpTotal;

    @Column(name = "nivel", nullable = false)
    private int level;

    @Column(name = "acord_gdpr", nullable = false)
    private boolean gdprConsent;

    @Column(name = "activ", nullable = false)
    private boolean active = true;

    @Column(name = "data_creare", nullable = false)
    private LocalDateTime createdAt;
}
