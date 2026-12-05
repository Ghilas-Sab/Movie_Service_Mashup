# Movie Service Mashup

Projet d'architecture logicielle (Java 21, Gradle multi-projet).

La base de films personnelle de Walter White est exposée par un service **Thrift**, puis croisée avec
l'API **TMDb** dans un service **REST Spring Boot**. Un **client en ligne de commande** permet de
consulter la fiche d'un film et d'ajouter un film vu.

📄 **Rapport : [`rapport.pdf`](rapport.pdf)** (source LaTeX dans [`docs/rapport/`](docs/rapport/))

## Architecture

```
            HTTP                       HTTPS
client  ───────────►  virtual  ─────────────►  API TMDb
   │                 (port 8080)
   │ Thrift              │ Thrift
   └──────────►  thrift + model  ◄──┘
                  (port 9090)
```

| Module    | Exercice | Rôle                                                        |
|-----------|----------|-------------------------------------------------------------|
| `model`   | 1        | Base de films en mémoire (pré-remplie avec 100 films)       |
| `thrift`  | 2        | Service Thrift exposant le modèle                           |
| `tmdb`    | 3        | Client de l'API REST TheMovieDB                             |
| `virtual` | 4        | Service REST combinant `thrift` et `tmdb`                   |
| `client`  | 5        | Client en ligne de commande                                 |

## Prérequis

- JDK 21
- Compilateur **Apache Thrift 0.19.0** dans le `PATH` (`thrift --version`)
- Une clé d'API TMDb (gratuite sur <https://www.themoviedb.org>)

## Compiler

```bash
./gradlew build
```

Génère le code Thrift, compile les cinq modules et lance les tests.

## Lancer

Dans trois terminaux, dans cet ordre :

```bash
# 1. Service Thrift (port 9090)
./gradlew :thrift:run

# 2. Service REST (port 8080)
export TMDB_API_KEY=<votre_cle>
./gradlew :virtual:bootRun

# 3. Client
./gradlew -q :client:run --args="find 'The Matrix'"
./gradlew -q :client:run --args="add 'Dune' 2021 2026-10-01 8"
```

Le service REST s'interroge aussi directement :
`curl "http://localhost:8080/movies?title=The%20Matrix"`

## Configuration (optionnelle)

| Où        | Paramètre                             | Défaut                  |
|-----------|---------------------------------------|-------------------------|
| `thrift`  | premier argument (port)               | `9090`                  |
| `virtual` | `server.port`, `thrift.host`, `thrift.port` (`application.properties`) | `8080`, `localhost`, `9090` |
| `client`  | `VIRTUAL_SERVICE_URL`                 | `http://localhost:8080` |
| `client`  | `THRIFT_HOST`, `THRIFT_PORT`          | `localhost`, `9090`     |

## Groupe

Ghilas (`model`, `thrift`) · Anas (`tmdb`) · Kamelia (`virtual`, `client`)
