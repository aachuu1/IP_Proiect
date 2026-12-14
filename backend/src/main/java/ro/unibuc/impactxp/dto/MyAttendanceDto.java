package ro.unibuc.impactxp.dto;

import ro.unibuc.impactxp.model.Attendance;
import ro.unibuc.impactxp.model.AttendanceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// prezenta voluntarului logat, afisata pe pagina de detalii a activitatii
public record MyAttendanceDto(
        AttendanceStatus status,
        LocalDateTime checkInTime,
        LocalDateTime checkOutTime,
        BigDecimal durationHours,
        BigDecimal confirmedHours,
        int xpAwarded
) {
    public static MyAttendanceDto from(Attendance a) {
        return new MyAttendanceDto(a.getStatus(), a.getCheckInTime(), a.getCheckOutTime(), a.getDurationHours(),
                a.getConfirmedHours(), a.getXpAwarded());
    }
}
