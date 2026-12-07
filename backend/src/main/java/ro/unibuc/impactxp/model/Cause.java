package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "cauze")
@Getter
@Setter
public class Cause {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nume")
    private String name;

    @Column(name = "culoare")
    private String color;
}
