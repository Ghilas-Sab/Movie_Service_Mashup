# thrift — Exercice 2

Service Apache Thrift qui expose les opérations du module `model`.

- `src/main/thrift/movie.thrift` : contrat (`MovieService`, `MovieDto`, `ServiceMovieNotFoundException`).
  Le code Java est généré à la compilation par la tâche Gradle `generateThrift`.
- `MovieServiceThriftImpl` : adapte le contrat Thrift au `MovieModel` (conversion `Movie` ↔ `MovieDto`)
- `MovieServiceServer` : serveur, port 9090 par défaut

```bash
./gradlew :thrift:run
```

Dépend de : `model`.
