package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.unibuc.impactxp.domain.QrCode;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QrCodeRepository extends JpaRepository<QrCode, Integer> {

    Optional<QrCode> findFirstByActivityIdAndActiveTrueOrderByGeneratedAtDesc(Integer activityId);

    Optional<QrCode> findByToken(UUID token);

    List<QrCode> findByShortCodeAndActiveTrue(String shortCode);

    boolean existsByActivityId(Integer activityId);

    /** Pasul (5) din 3.1.1: invalideaza orice token anterior al activitatii. */
    @Modifying
    @Query("update QrCode q set q.active = false where q.activity.id = :activityId and q.active = true")
    int deactivateAllForActivity(@Param("activityId") Integer activityId);
}
