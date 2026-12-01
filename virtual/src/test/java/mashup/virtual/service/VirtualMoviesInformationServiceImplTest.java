package mashup.virtual.service;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletionException;

import org.junit.jupiter.api.Test;

import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.ServiceMovieNotFoundException;
import mashup.tmdb.MovieInfoNotFoundException;
import mashup.tmdb.MovieInformationClient;
import mashup.tmdb.dto.CharacterDto;
import mashup.tmdb.dto.MovieInfoDto;
import mashup.virtual.dto.VirtualServiceMovieDTO;
import mashup.virtual.thrift.ThriftMovieClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VirtualMoviesInformationServiceImplTest {

    private static final MovieDto WATCHED_MATRIX = new MovieDto("The Matrix", (short) 1999, "2020-05-17", (short) 9);

    private final ThriftMovieClient watchedMatrixClient = title -> WATCHED_MATRIX;
    private final MovieInformationClient matrixInfoClient = title -> matrixInfo();

    @Test
    void combinesThriftAndTmdbInformation() throws Exception {
        VirtualMoviesInformationService service =
                new VirtualMoviesInformationServiceImpl(watchedMatrixClient, matrixInfoClient);

        VirtualServiceMovieDTO result = service.findMovieInformation("The Matrix");

        assertEquals("The Matrix", result.getTitle());
        assertEquals(1999, result.getYear());
        assertEquals(List.of("Action", "Science Fiction"), result.getGenres());
        assertEquals("Neo", result.getCharacters().get(0).getCharacterName());
        assertEquals("2020-05-17", result.getVisualisationDate());
        assertEquals(9, result.getPoints());
    }

    @Test
    void rejectsBlankTitle() {
        VirtualMoviesInformationService service =
                new VirtualMoviesInformationServiceImpl(watchedMatrixClient, matrixInfoClient);

        assertThrows(InvalidTitleException.class, () -> service.findMovieInformation(" "));
        assertThrows(InvalidTitleException.class, () -> service.findMovieInformation(null));
    }

    @Test
    void movieMissingFromThriftServiceIsNotFound() {
        ThriftMovieClient emptyClient = title -> {
            throw new ServiceMovieNotFoundException(title);
        };
        VirtualMoviesInformationService service =
                new VirtualMoviesInformationServiceImpl(emptyClient, matrixInfoClient);

        assertThrows(VirtualMovieNotFoundException.class, () -> service.findMovieInformation("Unknown"));
    }

    @Test
    void movieMissingFromTmdbIsNotFound() {
        MovieInformationClient emptyClient = title -> {
            throw new MovieInfoNotFoundException(title);
        };
        VirtualMoviesInformationService service =
                new VirtualMoviesInformationServiceImpl(watchedMatrixClient, emptyClient);

        assertThrows(VirtualMovieNotFoundException.class, () -> service.findMovieInformation("The Matrix"));
    }

    @Test
    void tmdbFailureIsReportedAsTmdbServiceException() {
        MovieInformationClient failingClient = title -> {
            throw new CompletionException(new IllegalStateException("TMDb down"));
        };
        VirtualMoviesInformationService service =
                new VirtualMoviesInformationServiceImpl(watchedMatrixClient, failingClient);

        assertThrows(TMDbServiceException.class, () -> service.findMovieInformation("The Matrix"));
    }

    private static MovieInfoDto matrixInfo() {
        try {
            CharacterDto neo = new CharacterDto("Neo", "Keanu Reeves",
                    URI.create("https://image.tmdb.org/t/p/w500/neo.jpg").toURL(),
                    "1964-09-02", null, "Beirut, Lebanon");
            return new MovieInfoDto("The Matrix", List.of("Action", "Science Fiction"),
                    URI.create("https://image.tmdb.org/t/p/w500/matrix.jpg").toURL(), 1999, List.of(neo));
        } catch (java.net.MalformedURLException e) {
            throw new IllegalStateException(e);
        }
    }
}
