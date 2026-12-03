package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unibuc.impactxp.domain.Enrollment;
import ro.unibuc.impactxp.domain.EnrollmentStatus;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    Optional<Enrollment> findByUserIdAndActivityId(Integer userId, Integer activityId);

    long countByActivityIdAndStatus(Integer activityId, EnrollmentStatus status);

    @EntityGraph(attributePaths = "user")
    List<Enrollment> findByActivityIdAndStatusOrderByEnrolledAtAsc(Integer activityId, EnrollmentStatus status);

    @EntityGraph(attributePaths = {"activity", "activity.cause", "activity.organization"})
    List<Enrollment> findByUserIdAndStatusOrderByEnrolledAtDesc(Integer userId, EnrollmentStatus status);

    @Query("""
            select e.activity.id, count(e) from Enrollment e
            where e.activity.id in :ids and e.status = ro.unibuc.impactxp.domain.EnrollmentStatus.ACTIVA
            group by e.activity.id
            """)
    List<Object[]> countActiveRaw(@Param("ids") Collection<Integer> ids);

    default Map<Integer, Long> countActiveByActivity(Collection<Integer> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return countActiveRaw(ids).stream()
                .collect(Collectors.toMap(r -> (Integer) r[0], r -> (Long) r[1]));
    }
}
