package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "jurnal_audit")
@Getter
@Setter
@NoArgsConstructor
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilizator_id")
    private Integer userId;

    @Column(name = "actiune", nullable = false)
    private String action;

    @Column(name = "entitate", nullable = false)
    private String entity;

    @Column(name = "entitate_id")
    private Integer entityId;

    @Column(name = "detalii")
    private String details;

    @Column(name = "data_actiune", nullable = false)
    private LocalDateTime createdAt;
}
