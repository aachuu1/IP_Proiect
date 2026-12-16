package ro.unibuc.impactxp.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.unibuc.impactxp.model.*;
import ro.unibuc.impactxp.repository.*;
import ro.unibuc.impactxp.service.GamificationService;
import ro.unibuc.impactxp.service.NotificationService;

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
    private final NotificationRepository notificationRepository;
    private final GamificationService gamificationService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository, OrganizationRepository organizationRepository,
                          CauseRepository causeRepository, ActivityRepository activityRepository,
                          EnrollmentRepository enrollmentRepository, AttendanceRepository attendanceRepository,
                          NotificationRepository notificationRepository, GamificationService gamificationService,
                          NotificationService notificationService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.causeRepository = causeRepository;
        this.activityRepository = activityRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.notificationRepository = notificationRepository;
        this.gamificationService = gamificationService;
        this.notificationService = notificationService;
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
        User elena = createUser("Elena Dobre", "elena@asmi.ro", Role.VOLUNTAR);
        User bertram = createUser("Bertram Dumitru", "bertram1@s.unibuc.ro", Role.VOLUNTAR);
        // cont nou, fara nicio activitate
        createUser("Vlad Georgescu", "vlad@s.unibuc.ro", Role.VOLUNTAR);
        User bianca = createUser("Bianca Toma", "bianca@s.unibuc.ro", Role.VOLUNTAR);

        Organization asmi = createOrganization(asmiUser, "ASMI", "Asociatia Studentilor la Matematica si Informatica",
                "Membru in board-ul ASMI, email institutional @s.unibuc.ro", OrganizationStatus.APROBATA);
        // cerere in asteptare, ca adminul sa aiba ce aproba in demo
        createOrganization(elena, "ASMI", "Asociatia Studentilor la Matematica si Informatica",
                "Coordonator voluntari ASMI", OrganizationStatus.IN_ASTEPTARE);
        // cerere respinsa, pe care Bianca o poate corecta si retrimite din profil
        createOrganization(bianca, "Clubul de Teatru Studentesc", "Trupa de teatru a studentilor",
                "Fara dovada", OrganizationStatus.RESPINSA);
        notificationService.send(bianca, "CONT_ORGANIZATOR", "Cerere de organizator respinsa",
                "Cererea pentru Clubul de Teatru Studentesc a fost respinsa. O poti corecta si retrimite din profil.");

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
                now.minusMinutes(20), now.plusHours(3), "Universitatea din Bucuresti", 20,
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

        // la colecta de azi: Mihai a facut check-in, Daria a stat exact minimul de 15 minute, Ioana nu a scanat
        Enrollment m = createEnrollment(mihai, colecta, now.minusDays(1));
        createAttendance(m, now.minusMinutes(8), null, AttendanceStatus.IN_CURS);
        Enrollment d = createEnrollment(daria, colecta, now.minusDays(1));
        createAttendance(d, now.minusMinutes(16), now.minusMinutes(1), AttendanceStatus.DE_VERIFICAT);
        createEnrollment(ioana, colecta, now.minusDays(1));

        // istoric pentru Bertram: cate o activitate de 4 ore pe saptamana
        Activity[] history = {
                pastActivity(asmi, "Educatie", "Meditatii la matematica", now.minusWeeks(7), 4),
                pastActivity(asmi, "Animale", "Ajutor la adapostul de caini", now.minusWeeks(6), 4),
                pastActivity(asmi, "Educatie", "Meditatii la informatica", now.minusWeeks(5), 4),
                pastActivity(asmi, "Cultura", "Ghizi la targul de carte", now.minusWeeks(4), 4),
                pastActivity(asmi, "Educatie", "Pregatire pentru olimpiada", now.minusWeeks(3), 4),
                atelier,
                curatenie,
        };

        // Bertram: profil complet, 34 de ore (pragul de certificat atins), 540 XP, nivel 4, streak 8
        Activity impadurire = pastActivity(asmi, "Mediu", "Impadurire la Comana", now.minusWeeks(8), 6);
        confirmWithRewards(bertram, impadurire, "6.00");
        for (Activity a : history) {
            confirmWithRewards(bertram, a, "4.00");
        }

        // activitate cu un singur loc liber, pentru mesajul "Nu mai sunt locuri"
        LocalDateTime nextEvent = now.plusDays(5).withHour(17).withMinute(0);
        Activity teatru = createActivity(asmi, "Cultura", "Seara de teatru pentru copii",
                "Ajutam la organizarea unui spectacol pentru copii.", nextEvent, nextEvent.plusHours(3),
                "Casa de Cultura a Studentilor", 2, "Nicio cerinta speciala.", ActivityStatus.PUBLICATA);
        createEnrollment(bertram, teatru, now.minusDays(1));

        // notificarile din istoric apar ca citite, ca in demo sa iasa in evidenta cele noi
        for (Notification n : notificationRepository.findAll()) {
            n.setRead(!n.getUser().getId().equals(bianca.getId()));
        }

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

    private Attendance confirmedAttendance(User user, Activity activity, LocalDateTime in, LocalDateTime out,
                                           String hours, int xp) {
        Attendance a = createAttendance(createEnrollment(user, activity, in.minusDays(3)), in, out,
                AttendanceStatus.CONFIRMATA);
        a.setConfirmed(true);
        a.setConfirmedHours(new BigDecimal(hours));
        a.setConfirmedAt(out.plusHours(1));
        a.setXpAwarded(xp);
        return a;
    }

    private Activity pastActivity(Organization org, String cause, String title, LocalDateTime day, int hours) {
        LocalDateTime start = day.withHour(10).withMinute(0);
        return createActivity(org, cause, title, "Activitate incheiata.", start, start.plusHours(hours),
                "Bucuresti", 20, null, ActivityStatus.FINALIZATA);
    }

    // prezenta confirmata, cu XP-ul, nivelul si insignele calculate de aplicatie;
    // se apeleaza in ordine cronologica, ca streak-ul sa iasa corect
    private void confirmWithRewards(User user, Activity activity, String hours) {
        Attendance a = confirmedAttendance(user, activity, activity.getStartAt(), activity.getEndAt(), hours, 0);
        gamificationService.onAttendanceConfirmed(a);
    }
}
