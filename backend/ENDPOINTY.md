# Kontrakt API backendu

Opis tego, co backend robi dzisiaj na branchu `port/ticket-service`. Nie trzeba zaglądać do servletów ani do frontu.

Przy każdej grupie jest znacznik:

- GOTOWE: front może podłączyć bez zmian w backendzie.
- DOPASOWAĆ: działa, ale front musi zmienić nazwy pól albo kolejność wywołań.
- NIE PODŁĄCZAĆ: kształt danych nie pasuje do frontu, czeka na zmiany w backendzie.

## Zasady wspólne

- Wszystko pod `/api`. Ciała żądań i odpowiedzi to JSON (`Content-Type: application/json`).
- Dostęp: `/api/admin/**` tylko rola `admin`, `/api/me/**` każdy zalogowany, reszta publiczna.
- Token: po logowaniu dostajesz `accessToken` (ważny 15 minut). Wysyłaj go w nagłówku `Authorization: Bearer <accessToken>`.
- Refresh token siedzi w ciasteczku `refresh_token` (HttpOnly, SameSite=Strict, ścieżka `/api/auth`). Front nie widzi go w JS. Żądania do `/api/auth/*` muszą iść z `credentials: "include"`.
- Roli nie czytaj z JWT, tylko z `GET /api/me`. Rola w JSON to `user` albo `admin`.
- Daty: `LocalDate` jako `"2000-05-17"`, data z godziną jako `"2026-11-24T10:15:30"` (czas UTC, bez znaku strefy).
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
| 403 | zalogowany, ale bez roli `admin` |
| 404 | brak zasobu albo id w adresie nie jest dodatnią liczbą |
| 409 | e-mail zajęty, niedozwolone przejście statusu zgłoszenia |
| 413 | za duże zdjęcie usługi |
| 501 | reset hasła (jeszcze nie zrobiony) |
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

### POST /api/auth/login (DOPASOWAĆ)

Publiczny.

```json
{ "email": "jan@example.com", "password": "haslo-min-12-znakow" }
```

Odpowiedź 200:

```json
{ "accessToken": "eyJ...", "tokenType": "Bearer", "expiresIn": 900 }
```

Do tego backend ustawia ciasteczko `refresh_token`. W odpowiedzi nie ma danych użytkownika, więc zaraz po logowaniu wywołaj `GET /api/me`. Zły e-mail lub hasło daje 401 z komunikatem "Nieprawidłowy e-mail lub hasło".

### POST /api/auth/register (DOPASOWAĆ)

Publiczny.

```json
{
  "email": "jan@example.com",
  "password": "haslo-min-12-znakow",
  "firstName": "Jan",
  "lastName": "Kowalski",
  "phone": "123456789",
  "dateOfBirth": "2000-05-17"
}
```

Wymagane: `email`, `password`, `firstName`, `lastName`. Opcjonalne: `phone`, `dateOfBirth`. Nie wysyłaj `confirmPassword`, porównanie haseł robi front. Backend go nie sprawdza i nie wiadomo, czy odrzuci nieznane pole.

Odpowiedź 201: `{ "id": 5, "email": "jan@example.com", "fullName": "Jan Kowalski", "role": "user" }`. Tokenów nie ma, po rejestracji trzeba wywołać login. E-mail zajęty daje 409.

### POST /api/auth/refresh (GOTOWE)

Bez body, backend czyta ciasteczko. Odpowiedź 200 jak przy logowaniu (nowy `accessToken`, nowe ciasteczko). Brak lub zły refresh token daje 401 "Sesja wygasła, zaloguj się ponownie" i czyści ciasteczko. Tokeny rotują: stary refresh token przestaje działać.

### POST /api/auth/logout (GOTOWE)

Bez body. Odpowiedź 204, ciasteczko jest usuwane, refresh token unieważniony. Działa też bez zalogowania.

### POST /api/auth/forgot-password i /api/auth/reset-password (NIE PODŁĄCZAĆ)

Zawsze 501 "Reset hasła nie jest jeszcze dostępny".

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

Wymagane: `firstName`, `lastName`, `email`. Brakujące `phone` albo `dateOfBirth` kasuje wartość (ustawia `null`), więc wysyłaj je zawsze, gdy użytkownik je ma. Odpowiedź 200: zaktualizowany profil w kształcie z `GET /api/me`. E-mail zajęty daje 409.

### PUT /api/me/password (DOPASOWAĆ)

Wymaga tokenu.

```json
{ "currentPassword": "stare", "newPassword": "nowe-min-12-znakow", "confirmNewPassword": "nowe-min-12-znakow" }
```

Formularz we froncie ma pole `confirmPassword`, a backend czeka na `confirmNewPassword`. Do zmiany po jednej ze stron.

Odpowiedź 200: nowe tokeny jak przy logowaniu. Wszystkie inne sesje są wylogowane, więc front musi podmienić `accessToken`. Złe obecne hasło, takie samo nowe hasło albo niezgodne potwierdzenie daje 400.

### Reguły walidacji danych konta

| Pole | Reguła |
|---|---|
| email | 1 do 254 znaków, format `a@b.c`, zapisywany małymi literami |
| password | 12 do 128 znaków, nie same spacje |
| firstName, lastName | niepuste, do 100 znaków |
| phone | opcjonalny, 6 do 20 znaków: cyfry, spacje, nawiasy, myślnik, `+` na początku |
| dateOfBirth | opcjonalna, `RRRR-MM-DD`, nie z przyszłości |

---

## Zgłoszenia napraw (NIE PODŁĄCZAĆ)

Endpointy działają, ale kształt danych różni się od `ticket.json` i formularza usługi. Poniżej stan faktyczny.

### Statusy

`NEW`, `ACCEPTED`, `IN_REPAIR`, `COMPLETED`, `CANCELLED`, `REJECTED` (wielkimi literami, tak jak w enumie). Front używa dziś `pending`, `accepted`, `in_progress`, `completed`.

Dozwolone przejścia: `NEW` do `ACCEPTED`, `REJECTED` albo `CANCELLED`. `ACCEPTED` do `IN_REPAIR` albo `CANCELLED`. `IN_REPAIR` do `COMPLETED` albo `CANCELLED`. Z `COMPLETED`, `CANCELLED` i `REJECTED` nie ma wyjścia. Ustawienie tego samego statusu to nie błąd (200 bez zmian).

### Kształt zgłoszenia

```json
{
  "id": 1001,
  "userId": 15,
  "deviceCategoryId": 1,
  "deviceName": "Dell Inspiron 15",
  "problemDescription": "Laptop nie uruchamia się po podłączeniu ładowarki.",
  "status": "NEW",
  "createdAt": "2026-11-24T10:15:30",
  "updatedAt": "2026-11-24T10:15:30"
}
```

Brakuje pól, których front używa: nazwa usługi, `scope`, `image`, technik, `completedAt`, dane klienta, koszt całkowity.

### Dla klienta (wymaga tokenu)

- `GET /api/me/repair-requests`: lista własnych zgłoszeń, od najnowszych.
- `GET /api/me/repair-requests/{id}`: szczegóły z komentarzami. Cudze zgłoszenie daje 404.
- `POST /api/me/repair-requests`: nowe zgłoszenie, odpowiedź 201.

```json
{ "deviceCategoryId": 1, "deviceName": "Dell Inspiron 15", "problemDescription": "Opis usterki" }
```

Wszystkie trzy pola są wymagane. `deviceName` do 100 znaków, `problemDescription` do 2000. Nieistniejąca `deviceCategoryId` daje 400. Formularz usługi wysyła dziś `serviceId`, `issueType`, `device`, `description`, a backend tych pól nie przyjmuje.

### Dla admina (rola `admin`)

- `GET /api/admin/repair-requests`: wszystkie zgłoszenia, od najnowszych. Opcjonalnie `?status=NEW` (wielkość liter bez znaczenia, zły status daje 400).
- `GET /api/admin/repair-requests/{id}`: szczegóły z komentarzami.
- `PUT /api/admin/repair-requests/{id}/status`: body `{ "status": "ACCEPTED" }`. Odpowiedź 200 to zgłoszenie. Niedozwolone przejście daje 409. Zmiana statusu nie przypisuje technika.
- `POST /api/admin/repair-requests/{id}/comments`: body `{ "kind": "MESSAGE", "content": "Tekst" }`, `kind` to `MESSAGE` albo `QUOTE`. Treść do 2000 znaków. Odpowiedź 201.

Szczegóły zgłoszenia to kształt zgłoszenia plus lista komentarzy:

```json
{
  "id": 1045,
  "...": "pola jak wyżej",
  "comments": [
    { "id": 1, "authorId": 3, "kind": "MESSAGE", "content": "Zgłoszenie przyjęte.", "createdAt": "2026-11-24T11:00:00" }
  ]
}
```

---

## Do uzgodnienia z frontem

1. Nazwa pola potwierdzenia hasła: `confirmPassword` czy `confirmNewPassword`.
2. Statusy zgłoszeń: zostają wielkie litery z backendu czy mapowanie na `pending`, `accepted`, `in_progress`, `completed`.
3. Kształt zgłoszenia: które pola z `ticket.json` backend ma dodać (usługa, zakres, klient, technik, koszt).
4. Tworzenie zgłoszenia: front wysyła `serviceId` i zakres, backend ma je przyjąć zamiast `deviceCategoryId`.
5. Przypisanie technika przy przyjęciu zgłoszenia i filtry "dostępne", "moje", "historia".
6. Dane użytkownika po logowaniu: osobne wywołanie `GET /api/me` (obecnie) czy rozszerzenie odpowiedzi logowania.
