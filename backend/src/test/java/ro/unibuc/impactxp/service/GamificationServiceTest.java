package ro.unibuc.impactxp.service;

import org.junit.jupiter.api.Test;
import ro.unibuc.impactxp.model.Vacation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

// testam formulele din raportul de proiectare (capitolul 3.2)
class GamificationServiceTest {

    // joi, 10 decembrie 2026
    private static final LocalDate THU = LocalDate.of(2026, 12, 10);

    @Test
    void levelThresholds() {
        assertEquals(50, GamificationService.xpRequired(1));
        assertEquals(150, GamificationService.xpRequired(2));
        assertEquals(300, GamificationService.xpRequired(3));
        assertEquals(750, GamificationService.xpRequired(5));
    }

    @Test
    void levelCanSkipSeveralLevels() {
        assertEquals(0, GamificationService.levelFor(49));
        assertEquals(1, GamificationService.levelFor(50));
        assertEquals(2, GamificationService.levelFor(181));
        assertEquals(4, GamificationService.levelFor(520));
    }

    @Test
    void xpFormulaAddsBonusBeforeMultiplier() {
        // (3 * 10 + 20) * 1.2 = 60, cazul Andreei din demo
        assertEquals(60, GamificationService.computeXp(new BigDecimal("3"), 10, 20, new BigDecimal("1.20")));
        // 3.5 * 10 * 1.1 = 38.5 -> 39
        assertEquals(39, GamificationService.computeXp(new BigDecimal("3.5"), 10, 0, new BigDecimal("1.10")));
    }

    @Test
    void consecutiveWeeksAreCounted() {
        List<LocalDate> dates = List.of(THU, THU.minusWeeks(1), THU.minusWeeks(2));
        assertEquals(3, GamificationService.streakWeeks(dates, THU, List.of()));
    }

    @Test
    void missingWeekResetsStreak() {
        List<LocalDate> dates = List.of(THU, THU.minusWeeks(2));
        assertEquals(1, GamificationService.streakWeeks(dates, THU, List.of()));
    }

    @Test
    void vacationDoesNotResetStreak() {
        LocalDate afterBreak = LocalDate.of(2027, 1, 14);
        List<LocalDate> dates = List.of(afterBreak, LocalDate.of(2026, 12, 17), LocalDate.of(2026, 12, 10));
        Vacation winter = new Vacation();
        winter.setStartDate(LocalDate.of(2026, 12, 21));
        winter.setEndDate(LocalDate.of(2027, 1, 10));

        assertEquals(3, GamificationService.streakWeeks(dates, afterBreak, List.of(winter)));
        assertEquals(1, GamificationService.streakWeeks(dates, afterBreak, List.of()));
    }

    @Test
    void currentStreakIsKeptUntilEndOfWeek() {
        List<LocalDate> dates = List.of(THU.minusWeeks(1), THU.minusWeeks(2));
        assertEquals(2, GamificationService.currentStreak(dates, THU, List.of()));
        assertEquals(0, GamificationService.currentStreak(List.of(THU.minusWeeks(2)), THU, List.of()));
    }
}
