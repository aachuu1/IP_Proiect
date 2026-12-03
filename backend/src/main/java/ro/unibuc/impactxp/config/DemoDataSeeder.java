package ro.unibuc.impactxp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.domain.*;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.CauseRepository;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Date demo pentru scenariul de prezentare (activitate ASMI de la publicare la gamification).
 * Ruleaza doar daca baza nu are utilizatori si app.seed.demo-data=true.
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    public static final String DEMO_PASSWORD = "Parola123!";

    private final AppProperties props;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final CauseRepository causeRepository;
    private final ActivityRepository activityRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public DemoDataSeeder(AppProperties props, UserRepository userRepository,
                          OrganizationRepository organizationRepository, CauseRepository causeRepository,
                          ActivityRepository activityRepository, PasswordEncoder passwordEncoder, Clock clock) {
        this.props = props;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.causeRepository = causeRepository;
        this.activityRepository = activityRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!props.seed().demoData() || userRepository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES);

        user("Radu Stan", "admin@impactxp.ro", Role.ADMIN, now);
        User asmiUser = user("ASMI Organizator", "asmi@impactxp.ro", Role.ORGANIZATOR, now);
        user("Andreea Popescu", "andreea@s.unibuc.ro", Role.VOLUNTAR, now);
        user("Mihai Ionescu", "mihai@s.unibuc.ro", Role.VOLUNTAR, now);
        User elena = user("Elena Dobre", "elena@lsg.ro", Role.VOLUNTAR, now);

        Organization asmi = organization(asmiUser, "ASMI",
                "Asociatia Studentilor la Matematica si Informatica",
                "Membru in board-ul ASMI, email institutional @s.unibuc.ro", OrganizationStatus.APROBATA, now);
        organization(elena, "Liga Studentilor la Geografie", "Organizatie studenteasca, Universitatea din Bucuresti",
                "Coordonator voluntari LSG", OrganizationStatus.IN_ASTEPTARE, now);

        LocalDateTime saturday = now.plusDays(7).withHour(9).withMinute(0);
        activity(asmi, "Mediu", "Plantare de copaci in Parcul Herastrau",
                "Alatura-te comunitatii ASMI pentru o dimineata in aer liber. Vom planta 50 de puieti si vom invata cum sa ii ingrijim.",
                saturday, saturday.plusHours(4), "Parcul Herastrau, Intrarea Charles de Gaulle", 30,
                "Haine comode, incaltaminte rezistenta si multa energie.", now);
        LocalDateTime tuesday = now.plusDays(4).withHour(16).withMinute(30);
        activity(asmi, "Educatie", "Atelier de robotica pentru liceeni",
                "Ii ajutam pe liceeni sa construiasca primul lor robot.",
                tuesday, tuesday.plusHours(3), "Facultatea de Matematica si Informatica", 15,
                "Cunostinte de baza de programare.", now);
        activity(asmi, "Comunitate", "Colecta de alimente",
                "Strangem si sortam alimente pentru banca de alimente.",
                now.minusMinutes(10), now.plusHours(3), "Universitatea din Bucuresti", 20,
                "Nicio cerinta speciala.", now);

        log.info("Date demo create. Conturi (parola '{}'): admin@impactxp.ro, asmi@impactxp.ro, "
                + "andreea@s.unibuc.ro, mihai@s.unibuc.ro, elena@lsg.ro", DEMO_PASSWORD);
    }

    private User user(String name, String email, Role role, LocalDateTime now) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
        u.setRole(role);
        u.setGdprConsent(true);
        u.setActive(true);
        u.setCreatedAt(now);
        return userRepository.save(u);
    }

    private Organization organization(User user, String name, String description, String proof,
                                      OrganizationStatus status, LocalDateTime now) {
        Organization o = new Organization();
        o.setUser(user);
        o.setName(name);
        o.setDescription(description);
        o.setMembershipProof(proof);
        o.setStatus(status);
        o.setRequestedAt(now);
        return organizationRepository.save(o);
    }

    private void activity(Organization org, String cause, String title, String description, LocalDateTime start,
                          LocalDateTime end, String location, int seats, String requirements, LocalDateTime now) {
        Activity a = new Activity();
        a.setOrganization(org);
        a.setCause(causeRepository.findByNameIgnoreCase(cause).orElseThrow());
        a.setTitle(title);
        a.setDescription(description);
        a.setStartAt(start);
        a.setEndAt(end);
        a.setLocation(location);
        a.setSeats(seats);
        a.setRequirements(requirements);
        a.setContact("voluntariat@asmi.ro");
        a.setStatus(ActivityStatus.PUBLICATA);
        a.setCreatedAt(now);
        activityRepository.save(a);
    }
}
