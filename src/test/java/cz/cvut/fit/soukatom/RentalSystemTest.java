package cz.cvut.fit.soukatom;

import com.jayway.jsonpath.JsonPath;
import cz.cvut.fit.soukatom.entity.User;
import cz.cvut.fit.soukatom.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RentalSystemTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    private User createAdminInDb() {
        User admin = new User(
                "Admin",
                "System",
                LocalDate.of(1990, 1, 1),
                "+420111222333",
                "admin.sys@pujcovna.cz",
                passwordEncoder.encode("admin123")
        );
        admin.setRole(User.UserRole.ROLE_ADMIN);
        return userRepository.saveAndFlush(admin);
    }

    private Long registerCustomer(String email, String phone, String password) throws Exception {
        String body = """
                {
                  "firstName": "Jan",
                  "lastName": "Novák",
                  "birthDate": "1998-03-10",
                  "phone": "%s",
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(phone, email, password);

        MvcResult res = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_CUSTOMER"))
                .andReturn();

        return ((Number) JsonPath.read(res.getResponse().getContentAsString(), "$.userId")).longValue();
    }

    private Long createEquipmentAsAdmin(long inventoryNumber) throws Exception {
        String body = """
                {
                  "type": "SHOES",
                  "brand": "OCUN",
                  "inventoryNumber": %d,
                  "manufactureDate": "2025-01-01",
                  "purchaseDate": "2025-02-01",
                  "condition": "Nový",
                  "parameters": {"velikost": "42"}
                }
                """.formatted(inventoryNumber);

        MvcResult res = mockMvc.perform(post("/api/equipment")
                        .with(httpBasic("admin.sys@pujcovna.cz", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();

        return ((Number) JsonPath.read(res.getResponse().getContentAsString(), "$.equipmentId")).longValue();
    }

    @Test
    @DisplayName("E2E: registrace -> vytvoření vybavení -> výpůjčka -> vrácení -> smazání účtu")
    void fullRentalLifecycleEndToEnd() throws Exception {
        createAdminInDb();
        Long customerId = registerCustomer("e2e.customer@example.com", "+420601111222", "heslo123");
        createEquipmentAsAdmin(88001L);

        // Customer verifies own profile via /api/users/me
        mockMvc.perform(get("/api/users/me")
                        .with(httpBasic("e2e.customer@example.com", "heslo123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("e2e.customer@example.com"));

        // Customer creates a rental (2 days)
        LocalDateTime from = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime to = from.plusDays(2);
        String rentalJson = """
                {
                  "userId": %d,
                  "fromDateTime": "%s",
                  "toDateTime": "%s",
                  "info": "E2E test výpůjčka",
                  "items": [{"type": "SHOES", "brand": "OCUN", "quantity": 1}]
                }
                """.formatted(customerId, from.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                to.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        MvcResult rentalRes = mockMvc.perform(post("/api/rentals")
                        .with(httpBasic("e2e.customer@example.com", "heslo123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rentalJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.equipmentList[0].inventoryNumber").value(88001))
                .andReturn();

        Long rentalId = ((Number) JsonPath.read(rentalRes.getResponse().getContentAsString(), "$.rentalId")).longValue();

        // Admin marks rental as returned
        mockMvc.perform(patch("/api/rentals/{id}/return", rentalId)
                        .with(httpBasic("admin.sys@pujcovna.cz", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnDateTime").isNotEmpty());

        // Customer can now delete own account (rental is returned)
        mockMvc.perform(delete("/api/users/{id}", customerId)
                        .with(httpBasic("e2e.customer@example.com", "heslo123")))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("E2E chybové stavy: krátká výpůjčka (400), kolize dostupnosti (409), blokované mazání účtu a vybavení (409)")
    void errorStatesInvalidDurationConflictAndBlockedDeletes() throws Exception {
        createAdminInDb();
        Long customerId = registerCustomer("e2e.err@example.com", "+420601333444", "heslo123");
        Long equipmentId = createEquipmentAsAdmin(88002L);

        LocalDateTime from = LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);

        // 1. Duration < 12h -> 400 Bad Request
        String tooShortJson = """
                {
                  "userId": %d,
                  "fromDateTime": "%s",
                  "toDateTime": "%s",
                  "items": [{"type": "SHOES", "brand": "OCUN", "quantity": 1}]
                }
                """.formatted(customerId,
                from.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                from.plusHours(4).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        mockMvc.perform(post("/api/rentals")
                        .with(httpBasic("e2e.err@example.com", "heslo123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooShortJson))
                .andExpect(status().isBadRequest());

        // 2. Valid rental takes the only available piece -> 201 Created
        String validJson = """
                {
                  "userId": %d,
                  "fromDateTime": "%s",
                  "toDateTime": "%s",
                  "items": [{"type": "SHOES", "brand": "OCUN", "quantity": 1}]
                }
                """.formatted(customerId,
                from.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                from.plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        mockMvc.perform(post("/api/rentals")
                        .with(httpBasic("e2e.err@example.com", "heslo123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated());

        // 3. Overlapping rental when stock is exhausted -> 409 Conflict
        mockMvc.perform(post("/api/rentals")
                        .with(httpBasic("e2e.err@example.com", "heslo123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isConflict());

        // 4. Customer cannot delete account while rental is active -> 409 Conflict
        mockMvc.perform(delete("/api/users/{id}", customerId)
                        .with(httpBasic("e2e.err@example.com", "heslo123")))
                .andExpect(status().isConflict());

        // 5. Admin cannot delete equipment referenced by a rental -> 409 Conflict
        mockMvc.perform(delete("/api/equipment/{id}", equipmentId)
                        .with(httpBasic("admin.sys@pujcovna.cz", "admin123")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("E2E zabezpečení: veřejný katalog (200), nepřihlášený (401), práva rolí (403 vs 200)")
    void securityRolesEnforcedEndToEnd() throws Exception {
        createAdminInDb();
        registerCustomer("e2e.sec@example.com", "+420601555666", "heslo123");

        // Public catalog accessible without auth
        mockMvc.perform(get("/api/equipment"))
                .andExpect(status().isOk());

        // Protected endpoint without auth -> 401
        mockMvc.perform(get("/api/rentals"))
                .andExpect(status().isUnauthorized());

        // Customer cannot list all users -> 403
        mockMvc.perform(get("/api/users")
                        .with(httpBasic("e2e.sec@example.com", "heslo123")))
                .andExpect(status().isForbidden());

        // Admin can list all users -> 200
        mockMvc.perform(get("/api/users")
                        .with(httpBasic("admin.sys@pujcovna.cz", "admin123")))
                .andExpect(status().isOk());
    }
}
