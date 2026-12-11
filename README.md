# TicketReservator — system rezerwacji biletów do kina

Aplikacja klient–serwer do rezerwacji miejsc na seanse kinowe. Backend w Spring Boot udostępnia REST API i zapisuje dane w SQLite, a frontend w React + TypeScript obsługuje klientów i administratora.

Projekt zaliczeniowy z przedmiotu *Zaawansowane programowanie w Java*.

## Funkcjonalności

**Klient**
- rejestracja i logowanie (JWT);
- przegląd repertuaru: filmy oraz seanse według dni i sal;
- wybór miejsc z podglądem wolnych i zajętych miejsc oraz podsumowaniem ceny;
- symulowana płatność w ciągu 15 minut od utworzenia rezerwacji;
- lista własnych rezerwacji z możliwością anulowania.

**Administrator**
- zarządzanie filmami, salami, miejscami i seansami (CRUD);
- podgląd i anulowanie wszystkich rezerwacji;
- import sal z miejscami oraz eksport sal i seansów w formatach JSON i XML.

## Stos technologiczny

| Obszar | Technologie |
| --- | --- |
| Backend | Java 17, Spring Boot 4.2, Spring Security, Spring Data JPA, Hibernate 7 |
| Baza danych | SQLite |
| Bezpieczeństwo | JWT (jjwt), BCrypt |
| Serializacja | Jackson (JSON, XML) |
| Dokumentacja API | springdoc-openapi, Swagger UI |
| Testy | JUnit 5, Mockito, MockMvc |
| Frontend | React 19, TypeScript, React Router, Vite |
| Budowanie | Gradle, npm |

## Uruchomienie

Wymagania: **JDK 17** oraz **Node.js** (wersja LTS).

### Backend

```bash
./gradlew bootRun
```

Na Windows: `gradlew.bat bootRun`. Serwer startuje na `http://localhost:8080`, a baza danych zapisuje się w pliku `database.db` w katalogu projektu. Schemat tabel tworzy się automatycznie przy starcie.

Przy pierwszym uruchomieniu aplikacja tworzy konto administratora. Jego e-mail i hasło są zdefiniowane w `src/main/resources/application.properties` (`app.admin.email`, `app.admin.password`).

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Aplikacja jest dostępna pod adresem `http://localhost:5173`. Serwer deweloperski Vite przekazuje żądania `/api` do backendu na porcie 8080, dlatego backend musi działać równolegle.

### Testy

```bash
./gradlew test
```

Testy jednostkowe sprawdzają pojedyncze klasy z zależnościami zastąpionymi przez Mockito. Testy integracyjne uruchamiają cały kontekst Springa, wysyłają żądania HTTP przez MockMvc i korzystają z tymczasowej bazy SQLite, więc nie zmieniają `database.db`.

## Dokumentacja API

Po uruchomieniu backendu:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- specyfikacja OpenAPI: `http://localhost:8080/v3/api-docs`

Aby wywołać zabezpieczone endpointy w Swagger UI, zaloguj się przez `POST /api/auth/login`, skopiuj token z odpowiedzi i wklej go w oknie **Authorize**.

### Najważniejsze endpointy

| Metoda | Ścieżka | Dostęp | Opis |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | wszyscy | rejestracja konta klienta |
| POST | `/api/auth/login` | wszyscy | logowanie, zwraca token JWT |
| GET | `/api/films`, `/api/halls`, `/api/screenings` | zalogowani | przegląd danych; seanse można filtrować `?filmId=` i `?date=` |
| POST, PUT, DELETE | `/api/films`, `/api/halls`, `/api/screenings` | ADMIN | zarządzanie danymi |
| GET, POST | `/api/halls/{hallId}/seats` | GET: zalogowani, POST: ADMIN | miejsca w sali |
| PUT, DELETE | `/api/seats/{id}` | ADMIN | edycja i usuwanie miejsca |
| GET | `/api/screenings/{id}/seats` | zalogowani | dostępność i ceny miejsc na seansie |
| GET | `/api/reservations` | zalogowani | klient: własne rezerwacje, ADMIN: wszystkie |
| POST | `/api/reservations` | zalogowani | utworzenie rezerwacji |
| POST | `/api/reservations/{id}/payment` | właściciel | symulowana płatność |
| POST | `/api/reservations/{id}/cancel` | właściciel lub ADMIN | anulowanie |
| GET | `/api/admin/export/halls?format=json\|xml` | ADMIN | eksport sal z miejscami |
| GET | `/api/admin/export/screenings?format=json\|xml` | ADMIN | eksport seansów, opcjonalnie `filmId` i `date` |
| POST | `/api/admin/import/halls` | ADMIN | import sal z pliku `.json` lub `.xml` (pole `file`) |

Błędy są zwracane w formacie `ProblemDetail`:

| Status | Znaczenie |
| --- | --- |
| 400 | niepoprawne dane, np. miejsce spoza sali seansu |
| 401 | brak tokenu, nieprawidłowy token lub błędne dane logowania |
| 403 | brak uprawnień roli albo cudza rezerwacja |
| 404 | zasób nie istnieje |
| 409 | konflikt: zajęte miejsce, nakładające się seanse, usuwanie danych powiązanych z innymi |

## Reguły biznesowe

**Cena miejsca**

```
cena = cena bazowa seansu × mnożnik typu miejsca × mnożnik technologii
```

| Typ miejsca | Mnożnik | | Technologia | Mnożnik |
| --- | --- | --- | --- | --- |
| STANDARD | 1,00 | | REGULAR (2D) | 1,00 |
| COUPLE | 1,80 | | THREE_D (3D) | 1,25 |
| | | | IMAX | 1,50 |

**Statusy rezerwacji**

- `PENDING` — rezerwacja utworzona i oczekuje na płatność. Miejsca są zajęte od razu.
- `CONFIRMED` — płatność przyjęta.
- `CANCELLED` — rezerwację anulował klient lub administrator, miejsca wracają do puli.
- `EXPIRED` — termin płatności minął, miejsca wracają do puli.

Dozwolone przejścia: `PENDING → CONFIRMED | CANCELLED | EXPIRED` oraz `CONFIRMED → CANCELLED`.

Termin płatności wynosi 15 minut. Zadanie w tle co 30 sekund oznacza przeterminowane rezerwacje jako `EXPIRED`. To samo miejsce nie może mieć dwóch aktywnych rezerwacji na jednym seansie: pilnuje tego serwis oraz częściowy unikalny indeks w bazie (`reservation_seats`, `WHERE active = 1`).

## Konfiguracja

Najważniejsze ustawienia w `src/main/resources/application.properties`:

| Klucz | Domyślnie | Opis |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:sqlite:database.db` | plik bazy danych |
| `jwt.expiration` | `86400000` | ważność tokenu w ms (24 h) |
| `app.admin.email`, `app.admin.password` | — | konto administratora tworzone przy starcie |
| `app.reservation.payment-timeout` | `15m` | czas na opłacenie rezerwacji |
| `app.reservation.expiration-check-interval` | `PT30S` | jak często sprawdzać przeterminowane rezerwacje |
| `app.pricing.seat-type-multipliers.*` | — | mnożniki cen według typu miejsca |
| `app.pricing.technology-multipliers.*` | — | mnożniki cen według technologii seansu |

## Import i eksport

Przykładowe pliki znajdują się w katalogu [`docs/examples`](docs/examples). Format importu sal:

```json
{
  "halls": [
    {
      "name": "Sala 4",
      "seats": [
        { "row": 1, "number": 1, "type": "STANDARD" },
        { "row": 1, "number": 2, "type": "COUPLE" }
      ]
    }
  ]
}
```

Import działa w jednej transakcji: jeśli którakolwiek sala lub miejsce jest niepoprawne albo nazwa sali już istnieje, żadne dane nie zostaną zapisane. Pliki XML są sprawdzane schematem `src/main/resources/files/halls.xsd`.

## Struktura projektu

```
src/main/java/org/example/ticketreservator/
├── auth/          rejestracja, logowanie, konto administratora
├── security/      konfiguracja Spring Security, filtr i serwis JWT
├── user/          encja użytkownika i role
├── film/          filmy
├── hall/          sale
├── seat/          miejsca w salach
├── screening/     seanse i kontrola kolizji
├── reservation/   rezerwacje, dostępność miejsc, płatność, ceny
├── files/         import i eksport JSON/XML
└── common/        obsługa błędów, konfiguracja OpenAPI

frontend/src/
├── api/           klient HTTP i moduły dla poszczególnych zasobów
├── auth/          sesja użytkownika i ochrona tras
├── components/    wspólne komponenty widoku
├── hooks/         ładowanie danych i obsługa akcji
└── pages/         widoki klienta, administratora i logowania
```

Kod backendu jest podzielony według funkcji: każdy pakiet zawiera własny kontroler, serwis, repozytorium, encje, DTO i wyjątki. Kontrolery obsługują wyłącznie HTTP, logika jest w serwisach, a wyjątki domenowe są zamieniane na statusy HTTP w jednym miejscu (`GlobalExceptionHandler`).

## Podział ról w zespole

| Osoba | Zakres prac |
| --- | --- |
| **Kiryl Shkabara** | konfiguracja projektu (Spring Boot, Gradle, SQLite); bezpieczeństwo: rejestracja, logowanie JWT, role; rezerwacje i ochrona przed podwójną rezerwacją; wycena biletów; symulowana płatność, statusy i wygasanie rezerwacji; dostępność miejsc na seansie; centralna obsługa błędów; dokumentacja Swagger; aplikacja frontendowa |
| **Ihor Shypilov** | katalog filmów z testami; konto administratora tworzone przy starcie; sale i miejsca; repertuar z filtrami i blokadą nakładających się seansów; eksport sal i seansów do JSON i XML; import sal z wycofaniem przy błędzie; blokada usuwania powiązanych danych (HTTP 409) |
