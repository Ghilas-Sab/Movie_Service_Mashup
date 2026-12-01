# Movie Service Mashup — Rapport

Groupe : Ghilas (`model`, `thrift`), Anas (`tmdb`), Kamlia (`virtual`, `client`).

## 1. Architecture globale

Le projet est un build Gradle multi-projet de cinq modules. Chaque module ne connaît que la couche
située juste en dessous de lui, et toujours à travers une interface.

| Module    | Rôle                                                                    | Dépend de          |
|-----------|-------------------------------------------------------------------------|--------------------|
| `model`   | Base de films de Walter White, en mémoire                               | —                  |
| `thrift`  | Service Apache Thrift qui expose le modèle sur le réseau                | `model`            |
| `tmdb`    | Client REST de l'API TheMovieDB                                         | —                  |
| `virtual` | Service REST Spring Boot qui combine `thrift` et `tmdb`                 | `thrift`, `tmdb`   |
| `client`  | Client en ligne de commande                                             | `virtual` (HTTP), `thrift` |

### 1.1 Abstractions du `VirtualMoviesInformationService`

Le service virtuel est une **façade** : il cache au contrôleur REST l'existence de deux sources de
données. Il ne dépend que de deux interfaces (`ThriftMovieClient`, `MovieInformationClient`), ce qui
permet de le tester sans réseau. Les deux **factories singleton** (`MovieModelFactory`,
`MovieInformationClientFactory`) fournissent les implémentations concrètes.

```mermaid
classDiagram
    direction LR
    class VirtualMoviesInformationController
    class VirtualMoviesInformationService { <<interface>> }
    class VirtualMoviesInformationServiceImpl
    class VirtualServiceMovieDTO
    class ThriftMovieClient { <<interface>> }
    class ThriftMovieClientImpl
    class MovieInformationClient { <<interface>> }
    class TMDbClientImpl
    class MovieInformationClientFactory { <<singleton>> }
    class MovieInfoDto
    class MovieService { <<interface>> }
    class MovieServiceThriftImpl
    class MovieDto
    class MovieModel { <<interface>> }
    class MovieModelImpl
    class MovieModelFactory { <<singleton>> }

    VirtualMoviesInformationController ..> VirtualMoviesInformationService
    VirtualMoviesInformationService <|.. VirtualMoviesInformationServiceImpl
    VirtualMoviesInformationServiceImpl ..> ThriftMovieClient
    VirtualMoviesInformationServiceImpl ..> MovieInformationClient
    VirtualMoviesInformationServiceImpl ..> VirtualServiceMovieDTO : creates
    MovieInfoDto <|-- VirtualServiceMovieDTO
    ThriftMovieClient <|.. ThriftMovieClientImpl
    ThriftMovieClientImpl ..> MovieService : remote call
    ThriftMovieClient ..> MovieDto
    MovieInformationClient <|.. TMDbClientImpl
    MovieInformationClientFactory ..> TMDbClientImpl : creates
    MovieInformationClient ..> MovieInfoDto
    MovieService <|.. MovieServiceThriftImpl
    MovieService ..> MovieDto
    MovieServiceThriftImpl ..> MovieModel
    MovieModel <|.. MovieModelImpl
    MovieModelFactory ..> MovieModelImpl : creates
```

### 1.2 Composants du client

Le client applique le pattern **commande** : `CommandFactory` transforme les arguments de la ligne de
commande en un objet `Command`, que `MovieClientApplication` exécute sans savoir de quelle opération
il s'agit. Les commandes ne connaissent que deux interfaces de **passerelle** ; le protocole réel
(HTTP ou Thrift) est isolé dans leurs implémentations, créées par `GatewayFactory` (singleton).

```mermaid
classDiagram
    direction LR
    class MovieClientApplication
    class CommandFactory
    class Command { <<interface>> }
    class FindMovieInformationCommand
    class AddMovieCommand
    class GatewayFactory { <<singleton>> }
    class MovieInformationGateway { <<interface>> }
    class MovieRegistrationGateway { <<interface>> }
    class RestMovieInformationGateway
    class ThriftMovieRegistrationGateway
    class MovieInformationDto
    class WatchedMovieDto

    MovieClientApplication ..> CommandFactory
    MovieClientApplication ..> GatewayFactory
    CommandFactory ..> Command : creates
    Command <|.. FindMovieInformationCommand
    Command <|.. AddMovieCommand
    FindMovieInformationCommand ..> MovieInformationGateway
    AddMovieCommand ..> MovieRegistrationGateway
    MovieInformationGateway <|.. RestMovieInformationGateway
    MovieRegistrationGateway <|.. ThriftMovieRegistrationGateway
    GatewayFactory ..> RestMovieInformationGateway : creates
    GatewayFactory ..> ThriftMovieRegistrationGateway : creates
    MovieInformationGateway ..> MovieInformationDto
    MovieRegistrationGateway ..> WatchedMovieDto
```

### 1.3 Séquence de `findMovieInformation`

Le service Thrift est interrogé en premier : c'est un appel local et peu coûteux, et un film que
Walter n'a pas vu se solde par un 404 sans solliciter TMDb.

```mermaid
sequenceDiagram
    actor User
    participant Client as client
    participant Ctrl as VirtualMoviesInformationController
    participant Facade as VirtualMoviesInformationServiceImpl
    participant Thrift as ThriftMovieClient
    participant Server as MovieServiceThriftImpl
    participant Model as MovieModel
    participant Tmdb as MovieInformationClient
    participant Api as API TMDb

    User->>Client: find "The Matrix"
    Client->>Ctrl: GET /movies?title=The Matrix
    Ctrl->>Facade: findMovieInformation(title)
    Facade->>Thrift: findMovieByTitle(title)
    Thrift->>Server: findMovieByTitle(title)
    Server->>Model: findMovieByTitle(title)
    Model-->>Server: Movie
    Server-->>Thrift: MovieDto
    Thrift-->>Facade: MovieDto
    Facade->>Tmdb: findMovieInformation(title)
    Tmdb->>Api: GET /search/movie
    Api-->>Tmdb: id du film
    par
        Tmdb->>Api: GET /movie/{id}
    and
        Tmdb->>Api: GET /movie/{id}/credits
    end
    loop pour chaque acteur
        Tmdb->>Api: GET /person/{id}
    end
    Tmdb-->>Facade: MovieInfoDto
    Facade-->>Ctrl: VirtualServiceMovieDTO
    Ctrl-->>Client: 200 + JSON
    Client-->>User: affichage
```

## 2. Modules

### 2.1 `model`

Package unique `mashup.model` : l'interface `MovieModel`, son implémentation en mémoire, la factory
singleton, les entités `Movie` et `VisualisationInfo`, et `MovieCatalogLoader`, qui pré-remplit le
modèle de la factory avec les 100 films de `movies.json`. Le titre sert d'identifiant : ajouter un
film déjà présent met à jour son année et lui ajoute un visionnage.

```mermaid
classDiagram
    class MovieModel {
        <<interface>>
        +addMovie(title: String, year: short, visualisationDate: LocalDate, punctuation: short)
        +findMovieByTitle(title: String) Movie
        +findMoviesByYear(year: short) List~Movie~
    }
    class MovieModelImpl { -movies: List~Movie~ }
    class MovieModelFactory {
        <<singleton>>
        +getModel()$ MovieModel
    }
    class Movie {
        -title: String
        -year: short
    }
    class VisualisationInfo {
        -visualisationDate: LocalDate
        -punctuation: short
    }
    class MovieNotFoundException
    MovieModel <|.. MovieModelImpl
    MovieModelFactory ..> MovieModelImpl : creates
    MovieModel ..> Movie
    MovieModel ..> MovieNotFoundException : throws
    Movie --> "*" VisualisationInfo : visualisationInfo
```

### 2.2 `thrift`

- `mashup.thrift` : `MovieServiceThriftImpl` (adaptateur entre le contrat Thrift et le modèle) et
  `MovieServiceServer` (point d'entrée, port 9090 par défaut).
- `mashup.thrift.generated` : classes générées à la compilation depuis `movie.thrift`
  (`MovieService`, `MovieDto`, `ServiceMovieNotFoundException`).

`MovieDto` est volontairement distinct de `Movie` : il est plat et ne transporte que le visionnage
le plus récent, avec une date sous forme de chaîne ISO (`yyyy-MM-dd`).

```mermaid
classDiagram
    class MovieService {
        <<interface>>
        +addMovie(movie: MovieDto)
        +findMovieByTitle(title: String) MovieDto
        +findMoviesByYear(year: short) List~MovieDto~
    }
    class MovieDto {
        -title: String
        -year: short
        -visualisationDate: String
        -points: short
    }
    class MovieServiceThriftImpl { -movieModel: MovieModel }
    class ServiceMovieNotFoundException
    MovieService <|.. MovieServiceThriftImpl
    MovieService ..> MovieDto : uses
    MovieService ..> ServiceMovieNotFoundException : throws
```

### 2.3 `tmdb`

- `mashup.tmdb` : l'interface `MovieInformationClient`, son implémentation `TMDbClientImpl`, la
  factory singleton et les exceptions.
- `mashup.tmdb.dto` : `MovieInfoDto` et `CharacterDto`.

Une recherche enchaîne trois types de requêtes : recherche par titre, détails et casting du film (en
parallèle), puis biographie de chaque acteur. La clé d'API est lue dans la variable d'environnement
`TMDB_API_KEY`.

```mermaid
classDiagram
    class MovieInformationClient {
        <<interface>>
        +findMovieInformation(title: String) MovieInfoDto
    }
    class TMDbClientImpl
    class MovieInformationClientFactory {
        <<singleton>>
        -client: MovieInformationClient
        +getClient()$ MovieInformationClient
    }
    class MovieInfoDto {
        -title: String
        -genres: List~String~
        -posterUrl: URL
        -year: int
    }
    class CharacterDto {
        -characterName: String
        -actorName: String
        -imageUrl: URL
        -birthday: String
        -deathday: String
        -placeOfBirth: String
    }
    class MovieInfoNotFoundException
    MovieInformationClient <|.. TMDbClientImpl
    MovieInformationClientFactory ..> TMDbClientImpl : creates
    MovieInformationClient ..> MovieInfoDto : uses
    MovieInformationClient ..> MovieInfoNotFoundException : throws
    MovieInfoDto --> "*" CharacterDto : characters
```

### 2.4 `virtual`

- `mashup.virtual.web` : contrôleur REST et traduction des exceptions en codes HTTP.
- `mashup.virtual.service` : la façade et la hiérarchie d'exceptions du service.
- `mashup.virtual.thrift` : client du service Thrift.
- `mashup.virtual.dto` : `VirtualServiceMovieDTO`.
- `mashup.virtual.config` : déclaration des beans Spring.

`VirtualServiceMovieDTO` **hérite** de `MovieInfoDto` et n'ajoute que les deux informations que seul
le service Thrift possède. Le titre et l'année, présents dans les deux sources, ne sont donc pas
dupliqués.

Toutes les erreurs métier héritent de `VirtualServiceException`, et chaque sous-classe correspond à
un code HTTP :

| Exception                           | Cas                                         | Code |
|-------------------------------------|---------------------------------------------|------|
| `InvalidTitleException`             | Titre absent ou vide                        | 400  |
| `VirtualMovieNotFoundException`     | Film absent du service Thrift ou de TMDb    | 404  |
| `TMDbServiceException`              | Appel TMDb en échec                         | 502  |
| `ThriftServiceUnavailableException` | Service Thrift injoignable                  | 503  |

```mermaid
classDiagram
    class VirtualMoviesInformationService {
        <<interface>>
        +findMovieInformation(title: String) VirtualServiceMovieDTO
    }
    class VirtualMoviesInformationServiceImpl
    class ThriftMovieClient {
        <<interface>>
        +findMovieByTitle(title: String) MovieDto
    }
    class MovieInformationClient { <<interface>> }
    class MovieInfoDto
    class VirtualServiceMovieDTO {
        -visualisationDate: String
        -points: int
    }
    class VirtualServiceException { <<abstract>> }
    VirtualMoviesInformationService <|.. VirtualMoviesInformationServiceImpl
    VirtualMoviesInformationServiceImpl ..> ThriftMovieClient
    VirtualMoviesInformationServiceImpl ..> MovieInformationClient
    VirtualMoviesInformationService ..> VirtualServiceMovieDTO
    MovieInfoDto <|-- VirtualServiceMovieDTO
    VirtualServiceException <|-- InvalidTitleException
    VirtualServiceException <|-- VirtualMovieNotFoundException
    VirtualServiceException <|-- TMDbServiceException
    VirtualServiceException <|-- ThriftServiceUnavailableException
```

### 2.5 `client`

- `mashup.client` : point d'entrée.
- `mashup.client.command` : `Command`, `CommandFactory` et une classe par opération.
- `mashup.client.gateway` : interfaces de passerelle, implémentations REST et Thrift, factory.
- `mashup.client.dto` : DTOs propres au client.

Le client possède ses propres DTOs : il ne dépend ni de `MovieInfoDto` ni de
`VirtualServiceMovieDTO`, seulement du JSON renvoyé par le service virtuel.

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute(out: PrintStream)
    }
    class MovieInformationGateway {
        <<interface>>
        +findMovieInformation(title: String) MovieInformationDto
    }
    class MovieRegistrationGateway {
        <<interface>>
        +addMovie(movie: WatchedMovieDto)
    }
    class MovieInformationDto {
        +title: String
        +year: int
        +genres: List~String~
        +posterUrl: String
        +visualisationDate: String
        +points: int
    }
    class CharacterInformationDto {
        +characterName: String
        +actorName: String
        +imageUrl: String
        +birthday: String
        +deathday: String
        +placeOfBirth: String
    }
    class WatchedMovieDto {
        +title: String
        +year: short
        +visualisationDate: String
        +points: short
    }
    MovieInformationGateway ..> MovieInformationDto
    MovieRegistrationGateway ..> WatchedMovieDto
    MovieInformationDto --> "*" CharacterInformationDto : characters
```

## 3. Compilation et installation

Prérequis : JDK 21, le compilateur `thrift` 0.19.0 dans le `PATH`, et une clé d'API TMDb.

```bash
# 1. Compiler et tester tous les modules
./gradlew build

# 2. Démarrer le service Thrift (port 9090)
./gradlew :thrift:run

# 3. Dans un autre terminal, démarrer le service virtuel (port 8080)
TMDB_API_KEY=<clé> ./gradlew :virtual:bootRun

# 4. Dans un troisième terminal, utiliser le client
./gradlew :client:run --args="find 'The Matrix'"
./gradlew :client:run --args="add 'Dune' 2021 2026-10-01 8"
```

Configuration optionnelle :

- service virtuel : `server.port`, `thrift.host`, `thrift.port` dans `application.properties` ;
- client : variables `VIRTUAL_SERVICE_URL`, `THRIFT_HOST`, `THRIFT_PORT`.

## 4. Problèmes connus

- Le service virtuel ne démarre pas si `TMDB_API_KEY` n'est pas définie.
- `findMoviesByYear` filtre sur l'année de sortie du film, alors que le sujet parle des films *vus*
  pendant l'année.
- La base de films est en mémoire : les films ajoutés sont perdus à l'arrêt du service Thrift.
- La recherche dans le modèle est exacte et sensible à la casse, alors que TMDb retient le premier
  résultat d'une recherche approximative ; les deux sources peuvent donc ne pas désigner le même film.
- `MovieDto` ne transporte que le visionnage le plus récent d'un film.
- Les notes décimales du catalogue initial sont arrondies à l'entier.
- Dans `tmdb`, les biographies des acteurs sont demandées l'une après l'autre : la réponse est lente
  pour un film au casting important. Une erreur d'un appel asynchrone y est remontée sous forme de
  `CompletionException` plutôt que de `TMDbClientException` (le service virtuel gère les deux).
- Le serveur Thrift (`TSimpleServer`) traite une seule requête à la fois.
- Le test d'intégration de `tmdb` est ignoré quand `TMDB_API_KEY` n'est pas définie.
