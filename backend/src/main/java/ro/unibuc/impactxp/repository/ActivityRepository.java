package ro.unibuc.impactxp.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ro.unibuc.impactxp.model.Activity;
import ro.unibuc.impactxp.model.ActivityStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Integer> {

    List<Activity> findByStatusAndEndAtAfterOrderByStartAtAsc(ActivityStatus status, LocalDateTime now);

    List<Activity> findByOrganizationIdOrderByStartAtDesc(Integer organizationId);

    // blocam randul activitatii la inscriere ca doi voluntari sa nu ia ultimul loc in acelasi timp
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Activity a where a.id = ?1")
    Optional<Activity> findByIdForUpdate(Integer id);
}
