package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

// in vacante streak-ul nu se pierde
@Entity
@Table(name = "vacante")
@Getter
@Setter
public class Vacation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nume")
    private String name;

    @Column(name = "data_start")
    private LocalDate startDate;

    @Column(name = "data_sfarsit")
    private LocalDate endDate;
}
