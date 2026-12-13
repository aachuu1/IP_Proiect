package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.BadgeTier;

import java.math.BigDecimal;

public record BadgeDto(Integer id, String name, String description, BadgeTier tier, BigDecimal thresholdHours,
                       CauseDto cause, boolean owned) {
}
