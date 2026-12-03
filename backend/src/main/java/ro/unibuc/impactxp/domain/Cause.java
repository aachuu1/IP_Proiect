package ro.unibuc.impactxp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cauze")
@Getter
@Setter
@NoArgsConstructor
public class Cause {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nume", nullable = false, unique = true)
    private String name;

    @Column(name = "culoare", nullable = false)
    private String color;
}
