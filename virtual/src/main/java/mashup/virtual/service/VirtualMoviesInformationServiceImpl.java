package mashup.virtual.service;

import java.util.concurrent.CompletionException;

import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.ServiceMovieNotFoundException;
import mashup.tmdb.MovieInfoNotFoundException;
import mashup.tmdb.MovieInformationClient;
import mashup.tmdb.TMDbClientException;
import mashup.tmdb.dto.MovieInfoDto;
import mashup.virtual.dto.VirtualServiceMovieDTO;
import mashup.virtual.thrift.ThriftMovieClient;

public class VirtualMoviesInformationServiceImpl implements VirtualMoviesInformationService {

    private final ThriftMovieClient thriftMovieClient;
    private final MovieInformationClient movieInformationClient;

    public VirtualMoviesInformationServiceImpl(ThriftMovieClient thriftMovieClient,
                                               MovieInformationClient movieInformationClient) {
        this.thriftMovieClient = thriftMovieClient;
        this.movieInformationClient = movieInformationClient;
    }

    @Override
    public VirtualServiceMovieDTO findMovieInformation(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidTitleException("The movie title must not be empty");
        }
        MovieDto watchedMovie = findWatchedMovie(title);
        MovieInfoDto movieInfo = findMovieInfo(title);
        return new VirtualServiceMovieDTO(movieInfo, watchedMovie.getVisualisationDate(), watchedMovie.getPoints());
    }

    private MovieDto findWatchedMovie(String title) {
        try {
            return thriftMovieClient.findMovieByTitle(title);
        } catch (ServiceMovieNotFoundException e) {
            throw new VirtualMovieNotFoundException("Movie not found in the movie database: " + title, e);
        }
    }

    private MovieInfoDto findMovieInfo(String title) {
        try {
            return movieInformationClient.findMovieInformation(title);
        } catch (MovieInfoNotFoundException e) {
            throw new VirtualMovieNotFoundException("Movie not found on TMDb: " + title, e);
        } catch (TMDbClientException | CompletionException e) {
            throw new TMDbServiceException("TMDb request failed for movie: " + title, e);
        }
    }
}
