package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.Cause;

public record CauseDto(Integer id, String name, String color) {

    public static CauseDto from(Cause c) {
        return new CauseDto(c.getId(), c.getName(), c.getColor());
    }
}
