# virtual

**Exercice 4** — **Propriétaire : Kamlia**

Service REST (Spring Boot) `VirtualMoviesInformationService` qui combine le client `tmdb` et le
client `thrift` pour produire une information de film unifiée.

## Opération

`GET /movies?title=<titre>` → `VirtualServiceMovieDTO` (JSON)

`VirtualServiceMovieDTO` hérite de `MovieInfoDto` (titre, année, genres, affiche, personnages venant
de TMDb) et y ajoute uniquement ce que seul le service Thrift connaît : `visualisationDate` et
`points`. Le titre et l'année ne sont donc pas dupliqués.

## Packages

- `mashup.virtual.web` : contrôleur REST et mapping des erreurs vers les codes HTTP
- `mashup.virtual.service` : façade `VirtualMoviesInformationService` et ses exceptions
- `mashup.virtual.thrift` : client du service Thrift (`ThriftMovieClient`)
- `mashup.virtual.dto` : `VirtualServiceMovieDTO`
- `mashup.virtual.config` : déclaration des beans Spring

## Codes HTTP

| Cas                                             | Code |
|-------------------------------------------------|------|
| Film trouvé dans les deux sources               | 200  |
| Titre absent ou vide                            | 400  |
| Film absent du service Thrift ou de TMDb        | 404  |
| Appel TMDb en échec                             | 502  |
| Service Thrift injoignable                      | 503  |

## Lancement

Le serveur Thrift doit tourner (`./gradlew :thrift:run`) et la variable `TMDB_API_KEY` doit être
définie, sinon le service ne démarre pas.

```bash
TMDB_API_KEY=<clé> ./gradlew :virtual:bootRun
```

Configuration (`application.properties`) : `server.port` (8080), `thrift.host` (localhost),
`thrift.port` (9090).

Dépend de : `thrift`, `tmdb`
