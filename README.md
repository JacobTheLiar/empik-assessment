## Jak uruchomić aplikację

## Uruchomienie

Sklonuj repozytorium na swój komputer za pomocą polecenia
```shell
git clone https://github.com/jacob-the-liar/empik-assesment.git
```

przejdź do katalogu źródeł projektu
```shell
cd empik-assesment/source
```

Skopiuj plik konfiguracji środowiska i ustaw wymagane wartości
```shell
cp .env-template .env
nano .env
```

Zbuduj i uruchom środowisko
```shell
podman-compose build
podman-compose up -d
```

## Uruchomienie developerskie

Uruchomienie developerskie polega na uruchomieniu tylko bazy danych oraz udostepnieniu poza kontener portu bazy 
danych w celu testowania aplikacji z użyciem API.

Całościowy skrypt uruchamiający jest w pliku `source/start-podman-dev.sh`

Przed pierwszym uruchomieniem należy dać uprawnienie uruchamiania

```shell
chmod +x source/start-podman-dev.sh
```

Następnie można uruchomić poleceniem 

```shell
cd source && ./start-podman-dev.sh
```


## Proces tworzenia aplikacji

Do generowania commit message użyta wtyczka AI-Assist od JetBrains - przyspiesza proces tworzenia commitów, 
jedyne miejsce, gdzie użyłem wsparcia AI by przyspieszyć proces pisania treści commit w zadowolający sposób.   
Jako wsad użyłem wytycznych ze strony https://www.conventionalcommits.org/en/v1.0.0/


Budowanie środowiska zacznę od dołu, czyli podejście BOTTOM TOP. To podejście pozwala mi na budowę aplikacji 
z gotowymi elementami do wstrzyknięcia i pracy. 

### Przygotowanie środowiska kontenerowego

Przygotowania zacząłem od zbudowania struktury katalogów. Główny katalog projektu zawiera pliki z dokumentacją 
`README .md` i treść zadania `TASK.md`. Dodatkowo jest tutaj główny plik `.gitignore` wykluczający pliki 
i katalogi zbędne w głównym repozytorium. Tutaj też jest katalog ze źródłami `source` gdzie są źródła serwisów.

W głównym katalogu `source` są pliki konfiguracji podman-compose oraz pliki konfiguracyjne dla serwisów `.env`. 
W katalogach zaś sa źródła poszczególnych serwisów. Przyjąłem zasadę budowania mono-repozytorium z racji możliwości 
uruchomienia całości i sprawdzenia, czy wszystko się spina. W wypadku tego projektu mamy jeden serwis `backend`, 
w którym jest rozwiązanie zadania z pliku `TASK.md` 

do działania jest niezbędne utworzenie pliku `.env`, kopiujemy pliki `.env-template`  na `.env` 
i wypełniamy odpowiednie wartości.

- `env` - plik konfiguracyjny dla serwisów
- `podman-compose.yaml` - plik konfiguracyjny dla podman-compose
- `podman-compose.override.yaml` - dodatkowy plik konfiguracyjny dla podman-compose, otwierający port bazy danych na zewnątrz w celu możliwości podpięcia środowiska developerskiego
- `start-podman-dev.sh` - skrypt uruchamiający podman-compose w trybie developerskim
  - ważne, aby włączyć możliwość uruchomienia `chmod +x start-podman-dev.sh`

### Przygotowanie podstawy backend

Użyto [Spring initializr](https://start.spring.io/index.html) do przygotowania core aplikacji backendowej.
Dodano zależności

- PostgreSQL Driver - sterownik komunikacji z bazą danych
- Spring Data JPA - biblioteka do komunikacji z bazą danych
- Lombok - biblioteka do generowania kodu
- Reactive HTTP Client - biblioteka do komunikacji z serwerami HTTP
- Flyway - biblioteka do migracji baz danych
- Validation API - biblioteka do walidacji danych
- SpringDoc OpenAPI - biblioteka do generowania dokumentacji API


### Schemat bazy

Założenia tabela z kuponami przechowuje:
- kod kuponu, ze znormalizowana wartością (użyty trigger) oraz check na kod literowo-cyfrowy 
- liczbę dostępnych kuponów w obiegu z warunkiem na przynajmniej jeden kod 
- kod kraju, którego dotyczy kod z constraint dla dwuliterowych kodów  
- timestamp utworzenia domyślnie dataczas wstawienia

Do tego tabela użyć kuponów
- nazwa kuponu klucz do tabeli z kuponami
- user_id - identyfikator użytkownika, który użył kuponu 
- oraz timestamp - dla celów ewentualnych raportów 

schemat
![img.png](source/assets/img.png)

### Repozytorium 

By zwalczyć race condition przy użyciu kuponu zastosowałem SELECT FOR UPDATE
z użyciem `@Lock(LockModeType.PESSIMISTIC_WRITE)`, blokuje wiersz kuponu
do czasu zakończenia bieżącej transakcji, uniemożliwiając równoczesne
przekroczenie limitu użyć. Dodatkową ochroną jest unique constraint na
tabeli `coupon_usages`.

https://www.baeldung.com/jpa-pessimistic-locking
https://beratyesbek.medium.com/pessimistic-and-optimistic-locking-in-jpa-spring-boot-aa59f2b906fa


### Serwis

W serwisie podczas tworzenia kuponu sprawdzamy, czy istnieje. Jak nie to dodajemy, 
w innym przypadku rzucamy wyjątkiem.

W serwisie podczas rejestracji użycia kuponu transakcja blokuje nasz wiersz kuponu.
Sprawdzamy, czy kupon jest dostępny w naszej lokalizacji, gdy nie leci wyjatek.
Dalej dla istniejącego kuponu sprawdzamy czy zostały wolne użycia 
i czy nie został użyty przez wskazanego usera. Jak wszystko się zgadza zapisujemy 
użycie inaczej wyjątek

#### Wyjatki
Wszystkie wyjątki są łapane przez globalny handler wyjątków.

#### Maperry

osobna klasa mapperów

### Controller

Standardowy kontroler z minimalną ilością kodu. W obu przypadkach tworzymy zasób stad kod 201, 
oba przez POST.  


### Serwis do pobierania IP -> countryCode

Serwis używający IP-API do pobierania `countryCode` z adresu IP

https://medium.com/@AlexanderObregon/client-ip-address-tracking-in-spring-boot-apis-358bde38296f
https://ip-api.com/docs/api:json


## Testy

Projekt zawiera testy jednostkowe pokrywające główną logikę biznesową aplikacji.

Testy serwisu `CouponServiceTest` weryfikują wszystkie ścieżki wykonania:
tworzenie kuponu, obsługę duplikatów, rejestrację użycia oraz przypadki błędne.

Testy komponentu `RealIpComponentTest` weryfikują poprawne wyciąganie adresu IP
klienta z nagłówków HTTP z uwzględnieniem przypadków brzegowych.

Uruchomienie testów:
```shell
cd source/backend/msc && mvn test
```

## Znane ograniczenia środowiska lokalnego

Funkcjonalność ograniczenia użycia kuponu do kraju (na podstawie adresu IP) nie działa poprawnie 
w środowisku lokalnym/kontenerowym. Requesty przychodzą z prywatnych adresów IP (np. 10.x.x.x), 
które ip-api.com zwraca jako pusty obiekt bez kodu kraju, co powoduje odrzucenie żądania.

W środowisku produkcyjnym za reverse proxy z poprawnie ustawionym nagłówkiem
X-Forwarded-For funkcjonalność działa zgodnie z założeniami.