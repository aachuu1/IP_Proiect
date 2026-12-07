package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.QrCode;

import java.util.List;
import java.util.Optional;

public interface QrCodeRepository extends JpaRepository<QrCode, Integer> {

    Optional<QrCode> findFirstByActivityIdAndActiveTrueOrderByGeneratedAtDesc(Integer activityId);

    List<QrCode> findByActivityIdAndActiveTrue(Integer activityId);
}
