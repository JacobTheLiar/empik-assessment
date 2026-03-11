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

Encje stworzone przy użyciu narzędzia IDE (Create JPA Entities from DB)
Przygotowanie repozytoriów oraz ich metod niezbędnych do obsługi zadania 

