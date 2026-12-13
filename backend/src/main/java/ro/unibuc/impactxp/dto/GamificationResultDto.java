package ro.unibuc.impactxp.dto;

import java.math.BigDecimal;
import java.util.List;

// ce a primit voluntarul la confirmarea prezentei
public record GamificationResultDto(
        int xpAwarded,
        int baseXp,
        int causeBonus,
        BigDecimal streakMultiplier,
        int streakWeeks,
        int previousLevel,
        int newLevel,
        List<String> newBadges,
        boolean certificateUnlocked
) {
}
