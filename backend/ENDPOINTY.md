# Kontrakt API backendu

Opis tego, co backend robi dzisiaj. Nie trzeba zaglądać do servletów ani do frontu.

Przy każdej grupie jest znacznik:

- GOTOWE: front może podłączyć bez zmian w backendzie.
- DOPASOWAĆ: działa, ale front musi zmienić nazwy pól albo kolejność wywołań.
- NIE PODŁĄCZAĆ: kształt danych nie pasuje do frontu, czeka na zmiany w backendzie.

## Zasady wspólne

- Wszystko pod `/api`. Ciała żądań i odpowiedzi to JSON (`Content-Type: application/json`).
- Dostęp: `/api/admin/**` tylko rola `admin`, `/api/me/**` każdy zalogowany, reszta publiczna.
- Token: po logowaniu dostajesz `accessToken` (ważny 3 minuty). Wysyłaj go w nagłówku `Authorization: Bearer <accessToken>`.
- Refresh token siedzi w ciasteczku `refresh_token` (HttpOnly, SameSite=Strict, ścieżka `/api/auth`). Front nie widzi go w JS. Żądania do `/api/auth/*` muszą iść z `credentials: "include"`.
- Roli nie czytaj z JWT, tylko z `GET /api/me`. Rola w JSON to `user` albo `admin`.
- Daty: `LocalDate` jako `"2000-05-17"`, data z godziną jako `"2026-11-24T10:15:30"` (czas UTC, bez znaku strefy; wyjątek to notatki zgłoszeń, które mają `Z`).
- Pole `null` oznacza brak wartości (np. telefon).

### Błędy

Każdy błąd ma ten sam kształt, a `message` można pokazać użytkownikowi:

```json
{ "timestamp": "2026-11-24T10:15:30Z", "status": 400, "message": "Pole „email” nie może być puste", "path": "/api/auth/register" }
```

| Status | Kiedy |
|---|---|
| 400 | zły JSON, brak wymaganego pola, nie przeszła walidacja, zły parametr w adresie |
| 401 | brak tokenu, token zły lub wygasły, zły login albo hasło, wygasła sesja przy refresh |
| 403 | zalogowany, ale bez roli `admin`; technik zmienia zgłoszenie prowadzone przez innego technika |
| 404 | brak zasobu albo id w adresie nie jest dodatnią liczbą |
| 409 | e-mail zajęty, niedozwolone przejście statusu, zgłoszenie przejęte już przez kogoś innego, drugie rozliczenie |
| 413 | za duże zdjęcie usługi |
| 500 | błąd serwera |

---

## Zdrowie

### GET /api/health (GOTOWE)

Publiczny. Odpowiedź 200: `{ "status": "UP" }`

---

## Katalog usług (GOTOWE)

Kształt usługi jest taki sam jak w `services.json`:

```json
{
  "id": 1,
  "name": "Naprawa laptopów i notebooków",
  "category": "Naprawa",
  "description": "Kompleksowy serwis laptopów.",
  "image": "/images/services/img2.png",
  "price": "od 100 zł",
  "duration": "1–3 dni",
  "warranty": "1 rok",
  "scope": ["Diagnoza i identyfikacja usterki", "Wymiana uszkodzonych podzespołów"],
  "isActive": true
}
```

`price` i `duration` to dowolny tekst. `warranty` i `image` mogą być `null`. Wgrane zdjęcia mają adres `/api/images/<plik>`.

### Publiczne

- `GET /api/services`: tylko aktywne usługi, sortowane po `id`. Opcjonalny parametr `category` (wielkość liter bez znaczenia, nieznana kategoria daje pustą listę).
- `GET /api/services/{id}`: jedna usługa, także nieaktywna. 404, gdy jej nie ma.
- `GET /api/service-categories`: kategorie, które mają aktywne usługi, np. `["Naprawa", "Wymiana", "Oprogramowanie", "Modernizacja"]`. Opcji "Wszystkie" nie ma, dodaje ją front.
- `GET /api/device-categories`: `[ { "id": 1, "name": "Laptop", "description": "..." } ]`, sortowane po nazwie.
- `GET /api/images/{plik}`: wgrane zdjęcie usługi.

### Panel technika (rola `admin`)

- `GET /api/admin/services`: wszystkie usługi, także nieaktywne, sortowane po `id`.
- `GET /api/admin/services/{id}`: jedna usługa.
- `GET /api/admin/service-categories`: wszystkie kategorie do listy wyboru w formularzu.
- `POST /api/admin/services`: nowa usługa, odpowiedź 201 z usługą.
- `PUT /api/admin/services/{id}`: zapis całej usługi, odpowiedź 200 z usługą.

POST i PUT przyjmują dwa formaty:

1. `application/json`: same dane usługi.
2. `multipart/form-data` (gdy jest nowe zdjęcie): część `service` z JSON-em usługi i część `image` z plikiem JPG, PNG albo WEBP (najwyżej 5 MB). Wgrany plik zastępuje pole `image`.

```js
const body = new FormData();
body.append("service", new Blob([JSON.stringify(serviceData)], { type: "application/json" }));
if (imageFile) body.append("image", imageFile);
```

Dane usługi to pola z formularza: `name`, `category`, `description`, `price`, `duration` są wymagane. `warranty`, `image`, `scope`, `isActive` są opcjonalne. Puste punkty `scope` są pomijane, brak `isActive` oznacza `true`. `category` musi być jedną z kategorii z `GET /api/admin/service-categories`, inaczej 400. Pusty `image` bez pliku usuwa zdjęcie. Za duży plik daje 413.

---

## Konto i sesja

### POST /api/auth/login (GOTOWE)

Publiczny.

```json
{ "email": "jan@example.com", "password": "haslo12345" }
```

Odpowiedź 200:

```json
{ "accessToken": "eyJ...", "tokenType": "Bearer", "expiresIn": 180, "role": "admin" }
```

Do tego backend ustawia ciasteczko `refresh_token`. `role` (`user` albo `admin`) wystarcza do wyboru widoków. Pełne dane użytkownika daje `GET /api/me`, potrzebne tylko w profilu. Zły e-mail lub hasło daje 401 z komunikatem "Nieprawidłowy e-mail lub hasło".

### POST /api/auth/register (GOTOWE)

Publiczny.

```json
{
  "email": "jan@example.com",
  "password": "haslo12345",
  "firstName": "Jan",
  "lastName": "Kowalski",
  "phone": "123456789",
  "dateOfBirth": "2000-05-17"
}
```

Wymagane: `email`, `password`, `firstName`, `lastName`. Opcjonalne: `phone`, `dateOfBirth`. Pole `confirmPassword` z formularza można wysłać, backend je pomija (porównanie haseł robi front).

Odpowiedź 201: `{ "id": 5, "email": "jan@example.com", "fullName": "Jan Kowalski", "role": "user" }`. Tokenów nie ma, po rejestracji trzeba wywołać login. E-mail zajęty daje 409.

### POST /api/auth/refresh (GOTOWE)

Bez body, backend czyta ciasteczko. Odpowiedź 200 jak przy logowaniu (nowy `accessToken`, nowe ciasteczko). Brak lub zły refresh token daje 401 "Sesja wygasła, zaloguj się ponownie" i czyści ciasteczko. Tokeny rotują: stary refresh token przestaje działać.

### POST /api/auth/logout (GOTOWE)

Bez body. Odpowiedź 204, ciasteczko jest usuwane, refresh token unieważniony. Działa też bez zalogowania.

### POST /api/auth/forgot-password (GOTOWE)

Publiczny. `{ "email": "jan@example.com" }`

Odpowiedź 202 `{ "message": "Jeśli konto o podanym adresie e-mail istnieje, wysłaliśmy instrukcję resetowania hasła." }`, także dla nieistniejącego konta. Mail z linkiem `/reset-password?token=...&email=...` (względem `APP_URL`) wysyła scheduler powiadomień. Link działa godzinę, jest jednorazowy, a nowa prośba unieważnia poprzedni link. Zły format e-maila daje 400.

### POST /api/auth/reset-password (GOTOWE)

Publiczny.

```json
{ "token": "z linku", "email": "z linku", "password": "NoweHaslo123!", "confirmPassword": "NoweHaslo123!" }
```

Wymagane: `token`, `password`. `email` i `confirmPassword` są opcjonalne, ale jeśli są, muszą się zgadzać. Odpowiedź 200 `{ "message": "Hasło zostało zresetowane. Możesz się teraz zalogować." }`. Wszystkie sesje użytkownika są unieważniane, a ciasteczko `refresh_token` czyszczone. Zły, zużyty albo wygasły token daje 400 "Link do resetowania hasła jest nieprawidłowy lub wygasł".

### GET /api/me (GOTOWE)

Wymaga tokenu. Odpowiedź 200:

```json
{
  "id": 5,
  "email": "jan@example.com",
  "firstName": "Jan",
  "lastName": "Kowalski",
  "phone": "123456789",
  "dateOfBirth": "2000-05-17",
  "role": "user",
  "createdAt": "2026-11-01T12:00:00"
}
```

### PUT /api/me (GOTOWE)

Wymaga tokenu. Zapisuje całe dane profilu (nie część).

```json
{ "firstName": "Jan", "lastName": "Kowalski", "email": "jan@example.com", "phone": "123456789", "dateOfBirth": "2000-05-17" }
```

Wymagane: `firstName`, `lastName`, `email`. Pusty albo brakujący `phone` kasuje telefon. Brakujące `dateOfBirth` zostawia zapisaną datę bez zmian. Odpowiedź 200: zaktualizowany profil w kształcie z `GET /api/me`. E-mail zajęty daje 409.

### PUT /api/me/password (GOTOWE)

Wymaga tokenu.

```json
{ "currentPassword": "stare", "newPassword": "nowe-haslo1", "confirmPassword": "nowe-haslo1" }
```

Odpowiedź 200: nowe tokeny i rola jak przy logowaniu. Wszystkie inne sesje są wylogowane, więc front musi podmienić `accessToken`. Złe obecne hasło, takie samo nowe hasło albo niezgodne potwierdzenie daje 400.

### Reguły walidacji danych konta

| Pole | Reguła |
|---|---|
| email | 1 do 254 znaków, format `a@b.c`, zapisywany małymi literami |
| password | 10 do 128 znaków, nie same spacje |
| firstName, lastName | niepuste, do 100 znaków |
| phone | opcjonalny, 6 do 20 znaków: cyfry, spacje, nawiasy, myślnik, `+` na początku |
| dateOfBirth | opcjonalna, `RRRR-MM-DD`, nie z przyszłości |

---

## Zgłoszenia napraw (GOTOWE)

Kształt danych jest taki jak w `public/data/ticket.json` i w `Reports.jsx`, więc front podmienia tylko źródło danych w `ticketService.js`.

### Cykl życia

| Status | Znaczenie |
|---|---|
| `pending` | nowe, czeka w kolejce na technika |
| `accepted` | technik przejął zgłoszenie |
| `in_progress` | w trakcie realizacji |
| `completed` | zakończone (wymaga wcześniejszego rozliczenia) |
| `cancelled` | anulowane przez klienta (przed przejęciem) albo technika |
| `rejected` | odrzucone z kolejki przez technika |

Przejścia: `pending` do `accepted` (to jest przejęcie), `rejected` albo `cancelled`. `accepted` do `in_progress` albo `cancelled`. `in_progress` do `completed` albo `cancelled`. Z `completed`, `cancelled` i `rejected` nie ma wyjścia. Ustawienie tego samego statusu to nie błąd (200 bez zmian). Niedozwolone przejście daje 409 z listą dozwolonych statusów w `message`.

Zasady:

- Przejęte zgłoszenie zmienia tylko technik, który je przejął (inny dostaje 403).
- Zgłoszenie z kolejki może odrzucić każdy technik.
- Notatki i rozliczenie można dodać tylko w `accepted` i `in_progress`.
- Rozliczenie dodaje się raz. Bez niego nie da się zakończyć zgłoszenia (409).
- Gdy dwóch techników przejmuje to samo zgłoszenie naraz, drugi dostaje 409 „Zgłoszenie przejął już inny technik”.

### Dla klienta (wymaga tokenu)

| Metoda i adres | Opis | Odpowiedź |
|---|---|---|
| `GET /api/me/repair-requests` | moje zgłoszenia, od najnowszych | 200, lista zgłoszeń klienta |
| `GET /api/me/repair-requests/{id}` | jedno zgłoszenie (cudze daje 404) | 200, zgłoszenie klienta |
| `POST /api/me/repair-requests` | nowe zgłoszenie z formularza usługi | 201, zgłoszenie klienta |
| `POST /api/me/repair-requests/{id}/cancel` | rezygnacja, dopóki technik nie przejął | 200, zgłoszenie klienta; 409 po przejęciu |

Nowe zgłoszenie to dokładnie obiekt `request` z `ServiceOrderForm.jsx`:

```json
{ "serviceId": 5, "issueType": "Diagnoza i identyfikacja usterki", "device": "Dell Inspiron 15", "description": "Laptop nie uruchamia się po podłączeniu ładowarki." }
```

`issueType` musi być jednym z `scope` usługi, usługa musi być aktywna. `device` do 100 znaków, `description` od 10 do 2000.

Zgłoszenie klienta (pola z `Reports.jsx` plus usługa, zakres, zakończenie, notatki serwisanta i koszt):

```json
{
  "id": 1052,
  "title": "Diagnoza i identyfikacja usterki",
  "service": "Naprawa komputerów stacjonarnych",
  "scope": "Diagnoza i identyfikacja usterki",
  "device": "Dell Inspiron 15",
  "description": "Laptop nie uruchamia się po podłączeniu ładowarki.",
  "createdAt": "2026-12-04",
  "status": "pending",
  "technician": null,
  "completedAt": null,
  "technicianNotes": [],
  "totalCost": null
}
```

`technicianNotes` ma ten sam kształt co w zgłoszeniu technika (niżej): notatki od najnowszych, rozliczenie z pozycjami to notatka `type: "settlement"`.

### Dla technika (rola `admin`)

| Metoda i adres | Opis | Odpowiedź |
|---|---|---|
| `GET /api/admin/repair-requests?view=available` | zakładka „Zgłoszenia”: `pending` bez technika | 200, lista zgłoszeń |
| `GET /api/admin/repair-requests?view=mine` | zakładka „Moje zgłoszenia”: moje `accepted` i `in_progress` | 200, lista zgłoszeń |
| `GET /api/admin/repair-requests?view=history` | zakładka „Historia napraw”: moje `completed` | 200, lista zgłoszeń |
| `GET /api/admin/repair-requests` | wszystkie (`view=all`) | 200, lista zgłoszeń |
| `GET /api/admin/repair-requests/{id}` | szczegóły | 200, zgłoszenie |
| `POST /api/admin/repair-requests/{id}/claim` | „Przejmij zgłoszenie” | 200, zgłoszenie |
| `PUT /api/admin/repair-requests/{id}/status` | body `{ "status": "in_progress" }` | 200, zgłoszenie |
| `POST /api/admin/repair-requests/{id}/notes` | body `{ "content": "Tekst" }`, do 2000 znaków | 201, notatka |
| `POST /api/admin/repair-requests/{id}/settlement` | końcowe rozliczenie, body niżej | 201, zgłoszenie |

Listy są od najnowszych. Wszystkie widoki przyjmują też filtry, które się łączą: `status` (np. `in_progress`), `serviceId`, `dateFrom` i `dateTo` (`RRRR-MM-DD`, data utworzenia, włącznie). Front może dalej filtrować u siebie, `filterTickets` dostaje te same pola.

Rozliczenie to pozycje z `RepairCost.jsx`. Sumę i notatkę z zestawieniem (`type: "settlement"`) wylicza backend, więc front nie skleja już tekstu:

```json
{ "items": [ { "name": "Gniazdo", "quantity": 1, "unitPrice": 45.90 }, { "name": "Robocizna", "quantity": 2, "unitPrice": 60 } ] }
```

Od 1 do 50 pozycji, nazwa do 100 znaków, ilość od 1 do 1000, cena od 0 do 1 000 000 z najwyżej dwoma miejscami po przecinku. Liczby mogą przyjść jako tekst z inputa (`"45.90"`).

Zgłoszenie (kształt z `ticket.json`):

```json
{
  "id": 1045,
  "device": "HP Pavilion 15",
  "image": "/images/services/img2.png",
  "service": "Naprawa laptopów i notebooków",
  "scope": "Wymiana uszkodzonej matrycy",
  "createdAt": "2026-11-08",
  "status": "completed",
  "technicianId": 3,
  "technician": "Jan Kowalski",
  "completedAt": "2026-11-11",
  "customer": { "id": 12, "firstName": "Adam", "lastName": "Kamiński", "email": "adam.kaminski@example.com", "phone": "000000006" },
  "updatedAt": "2026-11-11",
  "userNote": "Proszę o kontakt przed rozpoczęciem naprawy w celu ustalenia kosztów.",
  "technicianNotes": [
    { "id": 10453, "type": "settlement", "content": "Końcowe rozliczenie naprawy: ...", "technicianId": 3, "technician": "Jan Kowalski", "createdAt": "2026-11-11T13:30:00Z" }
  ],
  "totalCost": 450.00
}
```

`technicianNotes` są od najnowszych, `type` to `note` albo `settlement`. `createdAt` notatki ma strefę (`Z`), więc `new Date(...)` pokaże czas lokalny. `totalCost` jest `null`, dopóki nie ma rozliczenia.

### Co zmienić na froncie

- `ticketService.js`: `getAvailableTickets`, `getMyTickets`, `getRepairHistory` i `getTicketById` wołają odpowiednio `?view=available`, `?view=mine`, `?view=history` i `/{id}` zamiast filtrować `ticket.json`.
- `TicketDetails.jsx`: `currentTechnicianId` brać z `GET /api/me` (`id`), `handleClaim` woła `/claim` i podmienia zgłoszenie na odpowiedź.
- `TechnicalSection.jsx`: status przez `PUT /status`, notatka przez `POST /notes` (odpowiedź dopisać na początek `technicianNotes`), rozliczenie przez `POST /settlement` z samymi `items` i podmiana zgłoszenia na odpowiedź.
- `ServiceOrderForm.jsx`: `request` wysłać na `POST /api/me/repair-requests` zamiast `console.log`.
- `Reports.jsx`: `exampleReports` zastąpić `GET /api/me/repair-requests`.
