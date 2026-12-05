package mashup.thrift;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import org.apache.thrift.TException;

import mashup.model.Movie;
import mashup.model.MovieModel;
import mashup.model.MovieModelFactory;
import mashup.model.MovieNotFoundException;
import mashup.model.VisualisationInfo;
import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.MovieService;
import mashup.thrift.generated.ServiceMovieNotFoundException;

public class MovieServiceThriftImpl implements MovieService.Iface {

    private final MovieModel movieModel;

    public MovieServiceThriftImpl() {
        this(MovieModelFactory.getModel());
    }

    public MovieServiceThriftImpl(MovieModel movieModel) {
        this.movieModel = movieModel;
    }

    @Override
    public void addMovie(MovieDto movie) throws TException {
        movieModel.addMovie(movie.getTitle(), movie.getYear(),
                LocalDate.parse(movie.getVisualisationDate()), movie.getPoints());
    }

    @Override
    public MovieDto findMovieByTitle(String title) throws ServiceMovieNotFoundException, TException {
        try {
            Movie movie = movieModel.findMovieByTitle(title);
            return toDto(movie, latestVisualisation(movie, info -> true));
        } catch (MovieNotFoundException e) {
            throw new ServiceMovieNotFoundException(e.getMessage());
        }
    }

    @Override
    public List<MovieDto> findMoviesByYear(short year) throws TException {
        List<MovieDto> result = new ArrayList<>();
        for (Movie movie : movieModel.findMoviesByYear(year)) {
            result.add(toDto(movie, latestVisualisation(movie,
                    info -> info.getVisualisationDate().getYear() == year)));
        }
        return result;
    }

    private static MovieDto toDto(Movie movie, VisualisationInfo visualisation) {
        return new MovieDto(movie.getTitle(), movie.getYear(),
                visualisation.getVisualisationDate().toString(), visualisation.getPunctuation());
    }

    private static VisualisationInfo latestVisualisation(Movie movie, Predicate<VisualisationInfo> filter) {
        return movie.getVisualisationInfo().stream()
                .filter(filter)
                .max(Comparator.comparing(VisualisationInfo::getVisualisationDate))
                .orElseThrow(() -> new IllegalStateException("Movie without visualisation info: " + movie.getTitle()));
    }
}
