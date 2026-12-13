package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.Attendance;
import ro.unibuc.impactxp.model.AttendanceStatus;
import ro.unibuc.impactxp.model.Enrollment;
import ro.unibuc.impactxp.model.RegistrationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// un rand din lista de prezente a organizatorului; attendanceId e null daca voluntarul nu a scanat
public record AttendanceDto(
        Integer enrollmentId,
        Integer attendanceId,
        Integer userId,
        String userName,
        String userEmail,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,
        BigDecimal durationHours,
        RegistrationType registrationType,
        AttendanceStatus status,
        BigDecimal confirmedHours,
        int xpAwarded
) {
    public static AttendanceDto from(Enrollment e, Attendance a) {
        if (a == null) {
            return new AttendanceDto(e.getId(), null, e.getUser().getId(), e.getUser().getName(), e.getUser().getEmail(),
                    null, null, null, null, null, null, 0);
        }
        return new AttendanceDto(e.getId(), a.getId(), e.getUser().getId(), e.getUser().getName(), e.getUser().getEmail(),
                a.getCheckInTime(), a.getCheckOutTime(), a.getDurationHours(), a.getRegistrationType(), a.getStatus(),
                a.getConfirmedHours(), a.getXpAwarded());
    }
}
