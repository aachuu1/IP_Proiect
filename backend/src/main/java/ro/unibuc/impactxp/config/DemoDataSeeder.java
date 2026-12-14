package ro.unibuc.impactxp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// date de test pentru demo: se adauga doar daca baza e goala (nu are utilizatori)
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final String PASSWORD = "Parola123!";

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final CauseRepository causeRepository;
    private final ActivityRepository activityRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository, OrganizationRepository organizationRepository,
                          CauseRepository causeRepository, ActivityRepository activityRepository,
                          EnrollmentRepository enrollmentRepository, AttendanceRepository attendanceRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.causeRepository = causeRepository;
        this.activityRepository = activityRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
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
        User andreea = createUser("Andreea Popescu", "andreea@s.unibuc.ro", Role.VOLUNTAR);
        User mihai = createUser("Mihai Ionescu", "mihai@s.unibuc.ro", Role.VOLUNTAR);
        User daria = createUser("Daria Pavel", "daria@s.unibuc.ro", Role.VOLUNTAR);
        User ioana = createUser("Ioana Matei", "ioana@s.unibuc.ro", Role.VOLUNTAR);
        User elena = createUser("Elena Dobre", "elena@lsg.ro", Role.VOLUNTAR);

        Organization asmi = createOrganization(asmiUser, "ASMI", "Asociatia Studentilor la Matematica si Informatica",
                "Membru in board-ul ASMI, email institutional @s.unibuc.ro", OrganizationStatus.APROBATA);
        // cerere in asteptare, ca adminul sa aiba ce aproba in demo
        createOrganization(elena, "Liga Studentilor la Geografie", "Organizatie studenteasca, Universitatea din Bucuresti",
                "Coordonator voluntari LSG", OrganizationStatus.IN_ASTEPTARE);

        // activitati viitoare
        LocalDateTime saturday = now.plusDays(7).withHour(9).withMinute(0);
        createActivity(asmi, "Mediu", "Plantare de copaci in Parcul Herastrau",
                "Alatura-te comunitatii ASMI pentru o dimineata in aer liber. Vom planta 50 de puieti si vom invata cum sa ii ingrijim.",
                saturday, saturday.plusHours(4), "Parcul Herastrau, Intrarea Charles de Gaulle", 30,
                "Haine comode, incaltaminte rezistenta si multa energie.", ActivityStatus.PUBLICATA);

        LocalDateTime tuesday = now.plusDays(4).withHour(16).withMinute(30);
        createActivity(asmi, "Educatie", "Atelier de robotica pentru liceeni",
                "Ii ajutam pe liceeni sa construiasca primul lor robot.",
                tuesday, tuesday.plusHours(3), "Facultatea de Matematica si Informatica", 15,
                "Cunostinte de baza de programare.", ActivityStatus.PUBLICATA);

        // activitate deja inceputa, ca sa se poata genera codul QR in demo
        Activity colecta = createActivity(asmi, "Comunitate", "Colecta de alimente",
                "Strangem si sortam alimente pentru banca de alimente.",
                now.minusMinutes(10), now.plusHours(3), "Universitatea din Bucuresti", 20,
                "Nicio cerinta speciala.", ActivityStatus.PUBLICATA);

        // istoric pentru Andreea: Educatie acum 2 saptamani si Mediu saptamana trecuta
        // (55 XP + 66 XP = 121 XP, nivel 1); la colecta de azi primeste bonus de cauza noua, streak 3 si Explorer
        LocalDateTime twoWeeksAgo = now.minusWeeks(2).withHour(10).withMinute(0);
        Activity atelier = createActivity(asmi, "Educatie", "Atelier de robotica - prima editie",
                "Prima editie a atelierului de robotica.", twoWeeksAgo, twoWeeksAgo.plusHours(4),
                "Facultatea de Matematica si Informatica", 15, null, ActivityStatus.FINALIZATA);
        confirmedAttendance(andreea, atelier, twoWeeksAgo, twoWeeksAgo.plusMinutes(210), "3.50", 55);

        LocalDateTime lastWeek = now.minusWeeks(1).withHour(9).withMinute(0);
        Activity curatenie = createActivity(asmi, "Mediu", "Curatenie in Parcul Tineretului",
                "Curatam aleile si zonele verzi.", lastWeek, lastWeek.plusHours(4),
                "Parcul Tineretului", 25, null, ActivityStatus.FINALIZATA);
        confirmedAttendance(andreea, curatenie, lastWeek, lastWeek.plusHours(4), "4.00", 66);
        andreea.setXpTotal(121);
        andreea.setLevel(1);

        // istoric pentru Mihai: 3 ore pe Comunitate (50 XP); cu inca 2 ore ajunge la insigna Bronz
        Activity haine = createActivity(asmi, "Comunitate", "Colecta de haine",
                "Sortam haine pentru adapostul de noapte.", twoWeeksAgo.withHour(15), twoWeeksAgo.withHour(18),
                "Universitatea din Bucuresti", 20, null, ActivityStatus.FINALIZATA);
        confirmedAttendance(mihai, haine, twoWeeksAgo.withHour(15), twoWeeksAgo.withHour(18), "3.00", 50);
        mihai.setXpTotal(50);
        mihai.setLevel(1);

        // la colecta de azi: Mihai a facut check-in, Daria a plecat dupa 8 minute, Ioana nu a scanat
        Enrollment m = createEnrollment(mihai, colecta, now.minusDays(1));
        createAttendance(m, now.minusMinutes(8), null, AttendanceStatus.IN_CURS);
        Enrollment d = createEnrollment(daria, colecta, now.minusDays(1));
        createAttendance(d, now.minusMinutes(9), now.minusMinutes(1), AttendanceStatus.DURATA_INSUFICIENTA);
        createEnrollment(ioana, colecta, now.minusDays(1));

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

    private Activity createActivity(Organization org, String cause, String title, String description,
                                    LocalDateTime start, LocalDateTime end, String location, int seats,
                                    String requirements, ActivityStatus status) {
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
        a.setStatus(status);
        a.setCreatedAt(LocalDateTime.now());
        return activityRepository.save(a);
    }

    private Enrollment createEnrollment(User user, Activity activity, LocalDateTime when) {
        Enrollment e = new Enrollment();
        e.setUser(user);
        e.setActivity(activity);
        e.setEnrolledAt(when);
        return enrollmentRepository.save(e);
    }

    private Attendance createAttendance(Enrollment e, LocalDateTime in, LocalDateTime out, AttendanceStatus status) {
        Attendance a = new Attendance();
        a.setEnrollment(e);
        a.setCheckInTime(in);
        a.setCheckOutTime(out);
        a.setRegistrationType(RegistrationType.QR);
        a.setStatus(status);
        return attendanceRepository.save(a);
    }

    private void confirmedAttendance(User user, Activity activity, LocalDateTime in, LocalDateTime out,
                                     String hours, int xp) {
        Attendance a = createAttendance(createEnrollment(user, activity, in.minusDays(3)), in, out,
                AttendanceStatus.CONFIRMATA);
        a.setConfirmed(true);
        a.setConfirmedHours(new BigDecimal(hours));
        a.setConfirmedAt(out.plusHours(1));
        a.setXpAwarded(xp);
    }
}
