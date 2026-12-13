package ro.unibuc.impactxp.dto;

import java.math.BigDecimal;
import java.util.List;

// tot ce apare in profilul voluntarului
public record ProfileDto(
        Integer userId,
        String name,
        String email,
        int xpTotal,
        int level,
        int currentLevelXp,
        int nextLevelXp,
        BigDecimal confirmedHours,
        int confirmedActivities,
        int streakWeeks,
        BigDecimal streakMultiplier,
        BigDecimal certificateThresholdHours,
        int badgesOwned,
        List<BadgeDto> badges,
        List<CauseHoursDto> hoursByCause,
        List<HistoryItemDto> history
) {
}
