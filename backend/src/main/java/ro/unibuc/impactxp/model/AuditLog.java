package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

// jurnalul cu actiunile importante (cine, ce, cand)
@Entity
@Table(name = "jurnal_audit")
@Getter
@Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilizator_id")
    private Integer userId;

    @Column(name = "actiune")
    private String action;

    @Column(name = "entitate")
    private String entity;

    @Column(name = "entitate_id")
    private Integer entityId;

    @Column(name = "detalii")
    private String details;

    @Column(name = "data_actiune")
    private LocalDateTime createdAt;
}
