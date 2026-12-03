package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificari")
@Getter
@Setter
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilizator_id", nullable = false)
    private User user;

    @Column(name = "tip", nullable = false)
    private String type;

    @Column(name = "titlu", nullable = false)
    private String title;

    @Column(name = "mesaj", nullable = false)
    private String message;

    @Column(name = "citita", nullable = false)
    private boolean read;

    @Column(name = "data_creare", nullable = false)
    private LocalDateTime createdAt;
}
