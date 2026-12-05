package mashup.client.command;

import java.io.PrintStream;

import mashup.client.dto.WatchedMovieDto;
import mashup.client.gateway.MovieRegistrationGateway;

public class AddMovieCommand implements Command {

    private final MovieRegistrationGateway movieRegistrationGateway;
    private final WatchedMovieDto movie;

    public AddMovieCommand(MovieRegistrationGateway movieRegistrationGateway, WatchedMovieDto movie) {
        this.movieRegistrationGateway = movieRegistrationGateway;
        this.movie = movie;
    }

    @Override
    public boolean execute(PrintStream out) {
        movieRegistrationGateway.addMovie(movie);
        out.println("Movie added: " + movie.title() + " (" + movie.year() + "), watched on "
                + movie.visualisationDate() + ", score " + movie.points() + "/10");
        return true;
    }
}
