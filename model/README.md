# model

**Exercice 1** — **Propriétaire : Ghilas**

Modèle métier de la base de films de Walter White.

À implémenter (voir Figure 1 du sujet) :
- `MovieModel` (interface) : `addMovie`, `findMovieByTitle`, `findMoviesByYear`
- `MovieModelImpl` : implémentation
- `MovieCatalogLoader` : pré-remplit le modèle de la factory avec les 100 films de
  `src/main/resources/movies.json` (note arrondie à l'entier)
- `MovieModelFactory` (singleton) : `getModel()`
- `Movie`, `VisualisationInfo`
- `MovieNotFoundException`
