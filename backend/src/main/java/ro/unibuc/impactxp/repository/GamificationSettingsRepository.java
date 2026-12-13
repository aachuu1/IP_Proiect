package ro.unibuc.impactxp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.unibuc.impactxp.model.GamificationSettings;

public interface GamificationSettingsRepository extends JpaRepository<GamificationSettings, Integer> {
}
