package cz.cvut.fit.soukatom;

import cz.cvut.fit.soukatom.entity.Equipment;
import cz.cvut.fit.soukatom.entity.Equipment.Brand;
import cz.cvut.fit.soukatom.entity.Equipment.EquipmentType;
import cz.cvut.fit.soukatom.entity.Rental;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.entity.User.UserRole;
import cz.cvut.fit.soukatom.repository.EquipmentRepository;
import cz.cvut.fit.soukatom.repository.RentalRepository;
import cz.cvut.fit.soukatom.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Profile("!test")
public class DemoRunner implements CommandLineRunner {
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoRunner(UserRepository userRepository,
                      EquipmentRepository equipmentRepository,
                      RentalRepository rentalRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.rentalRepository = rentalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        List<Equipment> seededEquipment = seedEquipment();
        seedRentals(seededEquipment);
    }

    private void seedUsers() {
        createUserIfMissing("Admin", "Admin", LocalDate.of(1990, 1, 1),
                "+420123456789", "admin@pujcovna.cz", "admin123", UserRole.ROLE_ADMIN);

        // 2 zaměstnanci
        createUserIfMissing("Petr", "Dvořák", LocalDate.of(1993, 5, 14),
                "+420777111222", "petr.dvorak@pujcovna.cz", "heslo123", UserRole.ROLE_EMPLOYEE);
        createUserIfMissing("Klára", "Svobodová", LocalDate.of(1996, 9, 22),
                "+420777111333", "klara.svobodova@pujcovna.cz", "heslo123", UserRole.ROLE_EMPLOYEE);

        // 3 zákazníci
        createUserIfMissing("Jan", "Novák", LocalDate.of(1998, 3, 10),
                "+420602444555", "jan.novak@example.com", "heslo123", UserRole.ROLE_CUSTOMER);
        createUserIfMissing("Eva", "Procházková", LocalDate.of(2000, 11, 4),
                "+420603555666", "eva.prochazkova@example.com", "heslo123", UserRole.ROLE_CUSTOMER);
        createUserIfMissing("Tomáš", "Kučera", LocalDate.of(1995, 7, 19),
                "+420604666777", "tomas.kucera@example.com", "heslo123", UserRole.ROLE_CUSTOMER);
    }

    private void createUserIfMissing(String firstName, String lastName, LocalDate birthDate,
                                     String phone, String email, String rawPassword, UserRole role) {
        if (!userRepository.existsByEmail(email) && !userRepository.existsByPhone(phone)) {
            User user = new User(firstName, lastName, birthDate, phone, email, passwordEncoder.encode(rawPassword));
            user.setRole(role);
            userRepository.save(user);
        }
    }

    private List<Equipment> seedEquipment() {
        List<Equipment> created = new ArrayList<>();

        // SHOES (4 ks)
        created.add(createEquipmentIfMissing(1001L, EquipmentType.SHOES, Brand.SCARPA, "Výborný",
                LocalDate.of(2024, 3, 1), LocalDate.of(2024, 5, 10), Map.of("velikost", "39", "barva", "žlutá")));
        created.add(createEquipmentIfMissing(1002L, EquipmentType.SHOES, Brand.SCARPA, "Dobrý",
                LocalDate.of(2024, 3, 1), LocalDate.of(2024, 5, 10), Map.of("velikost", "41", "barva", "černá")));
        created.add(createEquipmentIfMissing(1003L, EquipmentType.SHOES, Brand.OCUN, "Výborný",
                LocalDate.of(2024, 6, 15), LocalDate.of(2024, 8, 1), Map.of("velikost", "42", "barva", "šedá")));
        created.add(createEquipmentIfMissing(1004L, EquipmentType.SHOES, Brand.OCUN, "Nový",
                LocalDate.of(2025, 1, 10), LocalDate.of(2025, 2, 20), Map.of("velikost", "43", "barva", "zelená")));

        // ROPE (3 ks)
        created.add(createEquipmentIfMissing(2001L, EquipmentType.ROPE, Brand.SINGING_ROCK, "Výborný",
                LocalDate.of(2024, 2, 1), LocalDate.of(2024, 4, 15), Map.of("délka (m)", "60", "průměr (mm)", "9.8")));
        created.add(createEquipmentIfMissing(2002L, EquipmentType.ROPE, Brand.SINGING_ROCK, "Dobrý",
                LocalDate.of(2023, 11, 1), LocalDate.of(2024, 1, 20), Map.of("délka (m)", "70", "průměr (mm)", "9.5")));
        created.add(createEquipmentIfMissing(2003L, EquipmentType.ROPE, Brand.OCUN, "Nový",
                LocalDate.of(2025, 1, 5), LocalDate.of(2025, 3, 1), Map.of("délka (m)", "60", "průměr (mm)", "9.5")));

        // BELAY_DEVICE (3 ks)
        created.add(createEquipmentIfMissing(3001L, EquipmentType.BELAY_DEVICE, Brand.OCUN, "Výborný",
                LocalDate.of(2024, 4, 1), LocalDate.of(2024, 6, 1), Map.of("hmotnost (g)", "82", "barva", "černá")));
        created.add(createEquipmentIfMissing(3002L, EquipmentType.BELAY_DEVICE, Brand.SINGING_ROCK, "Dobrý",
                LocalDate.of(2023, 9, 10), LocalDate.of(2023, 12, 1), Map.of("hmotnost (g)", "75", "barva", "šedá")));
        created.add(createEquipmentIfMissing(3003L, EquipmentType.BELAY_DEVICE, Brand.OCUN, "Nový",
                LocalDate.of(2025, 1, 15), LocalDate.of(2025, 2, 10), Map.of("hmotnost (g)", "82", "barva", "žlutá")));

        // CARABINER (6 ks)
        for (int i = 0; i < 6; i++) {
            Brand brand = (i < 3) ? Brand.SINGING_ROCK : Brand.OCUN;
            created.add(createEquipmentIfMissing(4001L + i, EquipmentType.CARABINER, brand, "Výborný",
                    LocalDate.of(2024, 5, 1), LocalDate.of(2024, 7, 1),
                    Map.of("typ uzávěru", "šroubovací HMS", "nosnost (kN)", "25")));
        }

        // HARNESS (4 ks)
        String[] harnessSizes = {"S", "M", "M", "L"};
        for (int i = 0; i < harnessSizes.length; i++) {
            Brand brand = (i % 2 == 0) ? Brand.OCUN : Brand.SINGING_ROCK;
            created.add(createEquipmentIfMissing(5001L + i, EquipmentType.HARNESS, brand, "Výborný",
                    LocalDate.of(2024, 3, 15), LocalDate.of(2024, 6, 1),
                    Map.of("velikost", harnessSizes[i], "barva", "tmavě šedá")));
        }

        // HELMET (4 ks)
        String[] helmetColors = {"bílá", "žlutá", "černá", "šedá"};
        for (int i = 0; i < helmetColors.length; i++) {
            Brand brand = (i < 2) ? Brand.SINGING_ROCK : Brand.OCUN;
            created.add(createEquipmentIfMissing(6001L + i, EquipmentType.HELMET, brand, "Výborný",
                    LocalDate.of(2024, 4, 20), LocalDate.of(2024, 6, 15),
                    Map.of("velikost", "UNI (52-60 cm)", "barva", helmetColors[i])));
        }

        // QUICKDRAW (5 ks)
        for (int i = 0; i < 5; i++) {
            Brand brand = (i < 3) ? Brand.OCUN : Brand.SINGING_ROCK;
            created.add(createEquipmentIfMissing(7001L + i, EquipmentType.QUICKDRAW, brand, "Dobrý",
                    LocalDate.of(2024, 2, 10), LocalDate.of(2024, 4, 1),
                    Map.of("délka (m)", "0.12", "nosnost (kN)", "22")));
        }

        // FERRATA_SET (3 ks)
        created.add(createEquipmentIfMissing(8001L, EquipmentType.FERRATA_SET, Brand.OCUN, "Výborný",
                LocalDate.of(2024, 5, 10), LocalDate.of(2024, 7, 15), Map.of("certifikace", "EN 958")));
        created.add(createEquipmentIfMissing(8002L, EquipmentType.FERRATA_SET, Brand.SINGING_ROCK, "Výborný",
                LocalDate.of(2024, 5, 10), LocalDate.of(2024, 7, 15), Map.of("certifikace", "EN 958")));
        created.add(createEquipmentIfMissing(8003L, EquipmentType.FERRATA_SET, Brand.OCUN, "Nový",
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 3, 10), Map.of("certifikace", "EN 958")));

        // CRASH_PAD (2 ks)
        created.add(createEquipmentIfMissing(9001L, EquipmentType.CRASH_PAD, Brand.OCUN, "Dobrý",
                LocalDate.of(2023, 8, 1), LocalDate.of(2023, 10, 1), Map.of("velikost", "100x120 cm", "hmotnost (g)", "4900")));
        created.add(createEquipmentIfMissing(9002L, EquipmentType.CRASH_PAD, Brand.OCUN, "Výborný",
                LocalDate.of(2024, 7, 1), LocalDate.of(2024, 9, 1), Map.of("velikost", "100x132 cm", "hmotnost (g)", "5600")));

        // CHALK_BAG (2 ks)
        created.add(createEquipmentIfMissing(9501L, EquipmentType.CHALK_BAG, Brand.OCUN, "Výborný",
                LocalDate.of(2024, 6, 1), LocalDate.of(2024, 8, 1), Map.of("barva", "žlutá")));
        created.add(createEquipmentIfMissing(9502L, EquipmentType.CHALK_BAG, Brand.SINGING_ROCK, "Nový",
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 2, 1), Map.of("barva", "černá")));

        return created;
    }

    private Equipment createEquipmentIfMissing(Long inventoryNumber, EquipmentType type, Brand brand,
                                               String condition, LocalDate manufactureDate,
                                               LocalDate purchaseDate, Map<String, Object> parameters) {
        if (equipmentRepository.existsByInventoryNumber(inventoryNumber)) {
            return null;
        }
        Equipment eq = new Equipment();
        eq.setInventoryNumber(inventoryNumber);
        eq.setType(type);
        eq.setBrand(brand);
        eq.setCondition(condition);
        eq.setManufactureDate(manufactureDate);
        eq.setPurchaseDate(purchaseDate);
        eq.setParameters(parameters);
        return equipmentRepository.save(eq);
    }

    private void seedRentals(List<Equipment> seededEquipment) {
        List<Equipment> allEquipment = equipmentRepository.findAll();
        if (allEquipment.isEmpty()) {
            return;
        }

        // 1. Aktivní výpůjčka – Jan Novák
        createRentalIfUserHasNone("jan.novak@example.com",
                LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(3).withHour(18).withMinute(0).withSecond(0).withNano(0),
                null,
                "Víkendové lezení v Českém ráji",
                pickEquipment(allEquipment, EquipmentType.SHOES, EquipmentType.HARNESS, EquipmentType.HELMET));

        // 2. Aktivní výpůjčka – Eva Procházková
        createRentalIfUserHasNone("eva.prochazkova@example.com",
                LocalDateTime.now().plusDays(4).withHour(8).withMinute(0).withSecond(0).withNano(0),
                LocalDateTime.now().plusDays(6).withHour(19).withMinute(0).withSecond(0).withNano(0),
                null,
                "Výjezd na skály – Srbsko",
                pickEquipment(allEquipment, EquipmentType.ROPE, EquipmentType.BELAY_DEVICE, EquipmentType.CARABINER, EquipmentType.QUICKDRAW));

        // 3. Vrácená výpůjčka – Tomáš Kučera
        LocalDateTime pastFrom = LocalDateTime.now().minusDays(5).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime pastTo = LocalDateTime.now().minusDays(3).withHour(17).withMinute(0).withSecond(0).withNano(0);
        createRentalIfUserHasNone("tomas.kucera@example.com",
                pastFrom,
                pastTo,
                pastTo.minusHours(1),
                "Ferrata Pastýřská stěna",
                pickEquipment(allEquipment, EquipmentType.FERRATA_SET, EquipmentType.HELMET, EquipmentType.CRASH_PAD));
    }

    private void createRentalIfUserHasNone(String email, LocalDateTime from, LocalDateTime to,
                                           LocalDateTime returnedAt, String info, List<Equipment> items) {
        User customer = userRepository.findByEmail(email).orElse(null);
        if (customer == null || !rentalRepository.findByUser(customer).isEmpty() || items.isEmpty()) {
            return;
        }
        Rental rental = new Rental();
        rental.setUser(customer);
        rental.setFromDateTime(from);
        rental.setToDateTime(to);
        rental.setReturnDateTime(returnedAt);
        rental.setInfo(info);
        rental.setEquipmentList(items);
        rentalRepository.save(rental);
    }

    private List<Equipment> pickEquipment(List<Equipment> all, EquipmentType... types) {
        List<Equipment> result = new ArrayList<>();
        for (EquipmentType type : types) {
            all.stream()
                    .filter(e -> e.getType() == type && !result.contains(e))
                    .findFirst()
                    .ifPresent(result::add);
        }
        return result;
    }
}
