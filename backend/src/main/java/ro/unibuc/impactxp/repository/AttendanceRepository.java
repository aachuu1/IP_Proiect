package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Attendance;
import ro.unibuc.impactxp.model.AttendanceStatus;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    Optional<Attendance> findByEnrollmentId(Integer enrollmentId);

    List<Attendance> findByEnrollmentActivityId(Integer activityId);

    List<Attendance> findByEnrollmentUserIdAndStatus(Integer userId, AttendanceStatus status);

    List<Attendance> findByEnrollmentUserIdOrderByCheckInTimeDesc(Integer userId);
}
