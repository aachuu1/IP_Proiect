package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificari")
@Getter
@Setter
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "utilizator_id")
    private User user;

    @Column(name = "tip")
    private String type;

    @Column(name = "titlu")
    private String title;

    @Column(name = "mesaj")
    private String message;

    @Column(name = "citita")
    private boolean read;

    @Column(name = "data_creare")
    private LocalDateTime createdAt;
}
