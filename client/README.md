# client — Exercice 5

Client en ligne de commande.

## Commandes

```bash
./gradlew :client:run --args="add 'The Matrix' 1999 2020-05-17 9"
./gradlew :client:run --args="find 'The Matrix'"
```

- `find <title>` : appelle `findMovieInformation(title)` sur `VirtualMoviesInformationService`
- `add <title> <year> <visualisationDate yyyy-MM-dd> <points 0-10>` : appelle `addMovie(MovieDto)`
  sur le service Thrift

## Packages

- `mashup.client.command` : pattern commande (`Command`, `CommandFactory`, une classe par opération)
- `mashup.client.gateway` : accès aux services distants derrière deux interfaces
  (`MovieInformationGateway` en REST, `MovieRegistrationGateway` en Thrift) et `GatewayFactory`
  (singleton)
- `mashup.client.dto` : DTOs propres au client, indépendants de ceux des autres modules

## Codes de sortie

`0` succès, `1` film introuvable ou service en erreur, `2` commande invalide.

## Configuration

Variables d'environnement optionnelles : `VIRTUAL_SERVICE_URL` (http://localhost:8080),
`THRIFT_HOST` (localhost), `THRIFT_PORT` (9090).

Dépend de : `virtual` (via HTTP), `thrift`
