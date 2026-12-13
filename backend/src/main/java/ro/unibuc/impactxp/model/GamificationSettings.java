package ro.unibuc.impactxp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

// parametrii pentru XP si insigne (un singur rand in tabela, cu id = 1)
@Entity
@Table(name = "setari_gamification")
@Getter
@Setter
public class GamificationSettings {

    @Id
    private Integer id;

    @Column(name = "xp_per_ora")
    private int xpPerHour;

    @Column(name = "bonus_cauza_noua")
    private int newCauseBonus;

    @Column(name = "multiplicator_2_sapt")
    private BigDecimal multiplier2Weeks;

    @Column(name = "multiplicator_3_sapt")
    private BigDecimal multiplier3Weeks;

    @Column(name = "multiplicator_4_sapt")
    private BigDecimal multiplier4Weeks;

    @Column(name = "multiplicator_5_sapt")
    private BigDecimal multiplier5Weeks;

    @Column(name = "prag_certificat_ore")
    private BigDecimal certificateThresholdHours;

    @Column(name = "explorer_min_cauze")
    private int explorerMinCauses;

    @Column(name = "explorer_min_ore")
    private BigDecimal explorerMinHours;

    // 2 saptamani: x1.1, 3: x1.2, 4: x1.3, 5 sau mai multe: x1.5
    public BigDecimal multiplierFor(int weeks) {
        if (weeks >= 5) return multiplier5Weeks;
        if (weeks == 4) return multiplier4Weeks;
        if (weeks == 3) return multiplier3Weeks;
        if (weeks == 2) return multiplier2Weeks;
        return BigDecimal.ONE;
    }
}
