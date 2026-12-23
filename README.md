# Vertikála — Půjčovna lezeckého vybavení

[![CI](https://github.com/soukatom/Climbing-gear-rental/actions/workflows/ci.yml/badge.svg)](https://github.com/soukatom/Climbing-gear-rental/actions/workflows/ci.yml)

Webová aplikace pro správu půjčovny lezeckého vybavení (semestrální práce z předmětu BI-TJV na FIT ČVUT).  
Projekt se skládá ze **Spring Boot REST API backendu**, relační databáze **PostgreSQL** a odděleného **webového klienta**.

---

## Funkční specifikace a business logika

Systém spravuje tři hlavní entity: **Uživatel (`User`)**, **Vybavení (`Equipment`)** a **Výpůjčka (`Rental`)**.

- **Kusová evidence vybavení:** Každý fyzický kus vybavení má vlastní inventární číslo, typ (`EquipmentType`), značku (`Brand`), datum výroby a nákupu, stav a rozšiřitelné parametry uložené v JSON (velikost, délka lana, průměr, nosnost apod.).
- **Chytré vytváření výpůjček:** Zákazník volí termín a požadované položky podle `(typ, značka, počet)`. Server v jedné transakci:
  1. ověří platnost intervalu (**12 hodin až 14 dní**),
  2. vyhledá volné kusy pomocí JPQL dotazu s **1hodinovou rezervou (bufferem)** před a po výpůjčce,
  3. upřednostní kusy, které aktuálně leží na skladě, případně ty s nejdřívějším termínem vrácení,
  4. přiřadí konkrétní fyzické kusy do M:N vazby `rental_equipment`.
- **Správa M:N vazby a životní cyklus výpůjčky:** Do aktivní výpůjčky lze přidávat a odebírat jednotlivé kusy vybavení. Po označení výpůjčky jako vrácené (`returnDateTime`) se záznam uzamkne proti dalším úpravám.
- **Role a zabezpečení:** Aplikace využívá Spring Security (HTTP Basic Auth, hesla hashovaná BCryptem) s rolemi `ROLE_ADMIN`, `ROLE_EMPLOYEE` a `ROLE_CUSTOMER`.

---

## Datový model

```mermaid
erDiagram
    USERS ||--o{ RENTAL : creates
    RENTAL }o--o{ EQUIPMENT : "rental_equipment (M:N)"

    USERS {
        Long user_id PK
        String first_name
        String last_name
        LocalDate birth_date
        String phone UK
        String email UK
        String password
        UserRole role
    }

    RENTAL {
        Long rental_id PK
        LocalDateTime from_date_time
        LocalDateTime to_date_time
        LocalDateTime return_date_time
        String info
        Long user_id FK
    }

    EQUIPMENT {
        Long equipment_id PK
        EquipmentType type
        Brand brand
        Long inventory_number UK
        LocalDate manufacture_date
        LocalDate purchase_date
        String condition
        JSON parameters
    }
```

---

## Použité technologie

- **Backend:** Java 21, Spring Boot 4, Spring WebMVC, Spring Data JPA / Hibernate, Spring Security, MapStruct, Springdoc OpenAPI (Swagger)
- **Databáze:** PostgreSQL 17 (persistentní úložiště v Docker volume)
- **Frontend klient:** HTML5, CSS3, modulární Vanilla JS (servírovaný přes Nginx)
- **Testování & CI:** JUnit 5, Mockito, AssertJ, MockMvc, H2 in-memory DB, GitHub Actions

---

## Demo účty (předvyplněná data)

Při prvním spuštění aplikace (`DemoRunner`) se automaticky naplní databáze ukázkovými daty: **6 uživatelů, 36 kusů vybavení a 3 výpůjčky** (2 aktivní, 1 vrácená).

| Role | Jméno | Email | Heslo |
|---|---|---|---|
| `ROLE_ADMIN` | Admin Admin | `admin@pujcovna.cz` | `admin123` |
| `ROLE_EMPLOYEE` | Petr Dvořák | `petr.dvorak@pujcovna.cz` | `heslo123` |
| `ROLE_EMPLOYEE` | Klára Svobodová | `klara.svobodova@pujcovna.cz` | `heslo123` |
| `ROLE_CUSTOMER` | Jan Novák | `jan.novak@example.com` | `heslo123` |
| `ROLE_CUSTOMER` | Eva Procházková | `eva.prochazkova@example.com` | `heslo123` |
| `ROLE_CUSTOMER` | Tomáš Kučera | `tomas.kucera@example.com` | `heslo123` |

---

## Přehled REST API

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI specifikace (JSON):** `http://localhost:8080/api-docs`

| Zdroj | Endpointy |
|---|---|
| **Users** | `GET /api/users`, `GET /api/users/me`, `GET /api/users/{id}`, `POST /api/users`, `PUT /api/users/{id}`, `PATCH /api/users/{id}/password`, `DELETE /api/users/{id}` |
| **Equipment** | `GET /api/equipment`, `GET /api/equipment/{id}`, `POST /api/equipment`, `PUT /api/equipment/{id}`, `DELETE /api/equipment/{id}` |
| **Rentals** | `GET /api/rentals`, `GET /api/rentals/{id}`, `GET /api/rentals/user/{userId}`, `POST /api/rentals`, `PUT /api/rentals/{id}`, `DELETE /api/rentals/{id}` |
| **Rentals (M:N & akce)** | `POST /api/rentals/{id}/equipment/{equipmentId}`, `DELETE /api/rentals/{id}/equipment/{equipmentId}`, `PATCH /api/rentals/{id}/return` |

---

## Požadavky a instalace Dockeru

Pro spuštění celé aplikace jedním příkazem potřebujete pouze **Docker** (není nutné instalovat Javu ani PostgreSQL):

- **Windows:** Nainstalujte [Docker Desktop for Windows](https://docs.docker.com/desktop/setup/install/windows-install/) (vyžaduje zapnuté WSL 2) a spusťte jej. Příkazy níže spouštějte v PowerShellu nebo Příkazovém řádku (CMD).
- **macOS:** Nainstalujte [Docker Desktop for Mac](https://docs.docker.com/desktop/setup/install/mac-install/) (Apple Silicon / Intel) a spusťte jej. Příkazy spouštějte v Terminálu.
- **Linux:** Nainstalujte Docker Engine a plugin `docker-compose-plugin` (např. na Ubuntu/Debian přes `sudo apt install docker.io docker-compose-v2` nebo dle [oficiálního návodu](https://docs.docker.com/engine/install/)). Pokud váš uživatel není ve skupině `docker`, přidávejte před příkazy `sudo`.

---

## Návod na spuštění

### 1. Klonování repozitáře
```bash
git clone https://github.com/soukatom/Climbing-gear-rental.git
cd Climbing-gear-rental
```

### 2. Spuštění celé aplikace přes Docker Compose (doporučeno)
Spustí **PostgreSQL**, **Java backend** i **webového klienta** najednou (funguje stejně na Linuxu, Windows i macOS):
```bash
docker compose up --build
```
*(První spuštění chvíli trvá, protože se stahují obrazy a sestavuje JAR. Pro běh na pozadí přidejte přepínač `-d`.)*

Po naběhnutí jsou služby dostupné na:
- **Webový klient:** `http://localhost:3000`
- **REST API / Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **PostgreSQL:** `localhost:5432` (databáze `pujcovna`, uživatel `admin`, heslo `heslo123`)

### Alternativa: Lokální vývoj (rychlejší restart backendu)
Pokud máte nainstalovanou **Javu 21**, můžete v Dockeru pustit jen databázi a klienta a backend spouštět lokálně přes Gradle:
```bash
docker compose up -d postgres client
```
A v dalším terminálu spustit backend:
- **Linux / macOS:**
  ```bash
  ./gradlew bootRun
  ```
- **Windows (PowerShell / CMD):**
  ```powershell
  .\gradlew.bat bootRun
  ```

---

## Spuštění testů

Testy běží izolovaně nad in-memory **H2** databází (nevyžadují běžící Docker ani PostgreSQL):

- **Linux / macOS:**
  ```bash
  ./gradlew test
  ```
- **Windows (PowerShell / CMD):**
  ```powershell
  .\gradlew.bat test
  ```

---

## Zastavení a odstranění Docker kontejnerů (úklid)

Příkazy jsou totožné pro **Linux, Windows i macOS** (spouštějte v kořenové složce projektu).  
Všechny příkazy `docker compose down` níže pracují **výhradně s kontejnery a prostředky vytvořenými tímto projektem** (`lezecka_db`, `lezecka_backend`, `lezecka_client`, projektová síť a volume `pgdata`) — **ostatních vašich Docker kontejnerů, volumes ani jiných projektů se nedotknou**.

1. **Zastavení a smazání kontejnerů tohoto projektu (data v databázi zůstanou zachována):**
   ```bash
   docker compose down
   ```

2. **Zastavení a smazání kontejnerů tohoto projektu + smazání dat v jeho databázi (odstraní pouze volume `pgdata`):**
   ```bash
   docker compose down -v
   ```

3. **Kompletní úklid tohoto projektu (kontejnery, volume `pgdata` i lokálně sestavený backend image):**
   ```bash
   docker compose down -v --rmi local
   ```

4. *(Volitelně)* Smazání i stažených základních obrazů použitých tímto projektem (`postgres:17`, `nginx:alpine`) — pokud je používá jiný kontejner, Docker je ponechá:
   ```bash
   docker compose down -v --rmi all
   ```
