package ro.unibuc.impactxp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.ActivityRepository;
import ro.unibuc.impactxp.repository.CauseRepository;
import ro.unibuc.impactxp.repository.OrganizationRepository;
import ro.unibuc.impactxp.repository.UserRepository;

import java.time.LocalDateTime;

// date de test pentru demo: se adauga doar daca baza e goala (nu are utilizatori)
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final String PASSWORD = "Parola123!";

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final CauseRepository causeRepository;
    private final ActivityRepository activityRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository, OrganizationRepository organizationRepository,
                          CauseRepository causeRepository, ActivityRepository activityRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.causeRepository = causeRepository;
        this.activityRepository = activityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        createUser("Radu Stan", "admin@impactxp.ro", Role.ADMIN);
        User asmiUser = createUser("ASMI Organizator", "asmi@impactxp.ro", Role.ORGANIZATOR);
        createUser("Andreea Popescu", "andreea@s.unibuc.ro", Role.VOLUNTAR);
        createUser("Mihai Ionescu", "mihai@s.unibuc.ro", Role.VOLUNTAR);
        User elena = createUser("Elena Dobre", "elena@lsg.ro", Role.VOLUNTAR);

        Organization asmi = createOrganization(asmiUser, "ASMI", "Asociatia Studentilor la Matematica si Informatica",
                "Membru in board-ul ASMI, email institutional @s.unibuc.ro", OrganizationStatus.APROBATA);
        // cerere in asteptare, ca adminul sa aiba ce aproba in demo
        createOrganization(elena, "Liga Studentilor la Geografie", "Organizatie studenteasca, Universitatea din Bucuresti",
                "Coordonator voluntari LSG", OrganizationStatus.IN_ASTEPTARE);

        LocalDateTime saturday = now.plusDays(7).withHour(9).withMinute(0);
        createActivity(asmi, "Mediu", "Plantare de copaci in Parcul Herastrau",
                "Alatura-te comunitatii ASMI pentru o dimineata in aer liber. Vom planta 50 de puieti si vom invata cum sa ii ingrijim.",
                saturday, saturday.plusHours(4), "Parcul Herastrau, Intrarea Charles de Gaulle", 30,
                "Haine comode, incaltaminte rezistenta si multa energie.");

        LocalDateTime tuesday = now.plusDays(4).withHour(16).withMinute(30);
        createActivity(asmi, "Educatie", "Atelier de robotica pentru liceeni",
                "Ii ajutam pe liceeni sa construiasca primul lor robot.",
                tuesday, tuesday.plusHours(3), "Facultatea de Matematica si Informatica", 15,
                "Cunostinte de baza de programare.");

        // activitate deja inceputa, ca sa se poata genera codul QR in demo
        createActivity(asmi, "Comunitate", "Colecta de alimente",
                "Strangem si sortam alimente pentru banca de alimente.",
                now.minusMinutes(10), now.plusHours(3), "Universitatea din Bucuresti", 20,
                "Nicio cerinta speciala.");

        System.out.println("Date demo create. Parola pentru toate conturile: " + PASSWORD);
    }

    private User createUser(String name, String email, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(PASSWORD));
        u.setRole(role);
        u.setGdprConsent(true);
        u.setCreatedAt(LocalDateTime.now());
        return userRepository.save(u);
    }

    private Organization createOrganization(User user, String name, String description, String proof,
                                            OrganizationStatus status) {
        Organization o = new Organization();
        o.setUser(user);
        o.setName(name);
        o.setDescription(description);
        o.setMembershipProof(proof);
        o.setStatus(status);
        o.setRequestedAt(LocalDateTime.now());
        return organizationRepository.save(o);
    }

    private void createActivity(Organization org, String cause, String title, String description,
                                LocalDateTime start, LocalDateTime end, String location, int seats, String requirements) {
        Activity a = new Activity();
        a.setOrganization(org);
        a.setCause(causeRepository.findByName(cause).orElseThrow());
        a.setTitle(title);
        a.setDescription(description);
        a.setStartAt(start);
        a.setEndAt(end);
        a.setLocation(location);
        a.setSeats(seats);
        a.setRequirements(requirements);
        a.setContact("voluntariat@asmi.ro");
        a.setStatus(ActivityStatus.PUBLICATA);
        a.setCreatedAt(LocalDateTime.now());
        activityRepository.save(a);
    }
}
