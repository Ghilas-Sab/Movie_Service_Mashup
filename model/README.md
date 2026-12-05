# model — Exercice 1

Modèle métier : la base de films de Walter White, en mémoire.

- `MovieModel` : `addMovie`, `findMovieByTitle`, `findMoviesByYear` (films vus pendant l'année)
- `MovieModelImpl` : implémentation (le titre sert d'identifiant)
- `MovieModelFactory` : singleton, `getModel()` renvoie le modèle pré-rempli
- `MovieCatalogLoader` : charge les 100 films de `src/main/resources/movies.json`
- `Movie`, `VisualisationInfo`, `MovieNotFoundException`

Dépend de : aucun module.
