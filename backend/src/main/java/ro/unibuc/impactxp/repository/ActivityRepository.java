package ro.unibuc.impactxp.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unibuc.impactxp.domain.Activity;
import ro.unibuc.impactxp.domain.ActivityStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Integer> {

    /** Activitatile publicate care nu s-au incheiat, filtrate dupa text (titlu/organizator) si cauza. */
    @EntityGraph(attributePaths = {"organization", "cause"})
    @Query("""
            select a from Activity a
            where a.status = :status
              and a.endAt >= :now
              and (:causeId is null or a.cause.id = :causeId)
              and (:q is null
                   or lower(a.title) like lower(concat('%', cast(:q as string), '%'))
                   or lower(a.organization.name) like lower(concat('%', cast(:q as string), '%')))
            order by a.startAt asc
            """)
    List<Activity> search(@Param("status") ActivityStatus status,
                          @Param("now") LocalDateTime now,
                          @Param("causeId") Integer causeId,
                          @Param("q") String q);

    @EntityGraph(attributePaths = {"organization", "cause"})
    List<Activity> findByOrganizationIdOrderByStartAtDesc(Integer organizationId);

    @EntityGraph(attributePaths = {"organization", "organization.user", "cause"})
    @Query("select a from Activity a where a.id = :id")
    Optional<Activity> findDetailedById(@Param("id") Integer id);

    /** Blocare pesimista a randului activitatii: serializeaza inscrierile concurente (SP05). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Activity a where a.id = :id")
    Optional<Activity> findByIdForUpdate(@Param("id") Integer id);
}
