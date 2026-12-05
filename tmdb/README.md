# tmdb — Exercice 3

Client de l'API REST TheMovieDB.

- `MovieInformationClient` : `findMovieInformation(title): MovieInfoDto`
- `TMDbClientImpl` : recherche du film, détails et casting en parallèle, puis biographie de chaque
  acteur (en parallèle, par lots de 20)
- `MovieInformationClientFactory` : singleton, `getClient()`
- `dto` : `MovieInfoDto`, `CharacterDto`
- `MovieInfoNotFoundException` (film introuvable), `TMDbClientException` (erreur technique)

La clé d'API est lue dans la variable d'environnement `TMDB_API_KEY`.

Dépend de : aucun module.
