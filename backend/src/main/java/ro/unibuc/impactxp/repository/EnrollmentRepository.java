package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.Enrollment;
import ro.unibuc.impactxp.model.EnrollmentStatus;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    Optional<Enrollment> findByUserIdAndActivityId(Integer userId, Integer activityId);

    long countByActivityIdAndStatus(Integer activityId, EnrollmentStatus status);

    List<Enrollment> findByActivityIdAndStatusOrderByEnrolledAtAsc(Integer activityId, EnrollmentStatus status);

    List<Enrollment> findByUserIdAndStatusOrderByEnrolledAtDesc(Integer userId, EnrollmentStatus status);
}
