package mashup.client.command;

import java.io.PrintStream;

import mashup.client.dto.CharacterInformationDto;
import mashup.client.dto.MovieInformationDto;
import mashup.client.gateway.MovieInformationGateway;
import mashup.client.gateway.MovieInformationNotFoundException;

public class FindMovieInformationCommand implements Command {

    private final MovieInformationGateway movieInformationGateway;
    private final String title;

    public FindMovieInformationCommand(MovieInformationGateway movieInformationGateway, String title) {
        this.movieInformationGateway = movieInformationGateway;
        this.title = title;
    }

    @Override
    public boolean execute(PrintStream out) {
        try {
            print(movieInformationGateway.findMovieInformation(title), out);
            return true;
        } catch (MovieInformationNotFoundException e) {
            out.println(e.getMessage());
            return false;
        }
    }

    private static void print(MovieInformationDto movie, PrintStream out) {
        out.println(movie.title() + " (" + movie.year() + ")");
        out.println("  Genres  : " + (movie.genres() == null ? "" : String.join(", ", movie.genres())));
        out.println("  Poster  : " + valueOrUnknown(movie.posterUrl()));
        out.println("  Watched : " + movie.visualisationDate());
        out.println("  Score   : " + movie.points() + "/10");
        out.println("  Characters:");
        if (movie.characters() != null) {
            movie.characters().forEach(character -> print(character, out));
        }
    }

    private static void print(CharacterInformationDto character, PrintStream out) {
        out.println("    - " + character.characterName() + " : " + character.actorName());
        out.println("        born " + valueOrUnknown(character.birthday())
                + " in " + valueOrUnknown(character.placeOfBirth())
                + (character.deathday() == null ? "" : ", died " + character.deathday()));
        out.println("        picture " + valueOrUnknown(character.imageUrl()));
    }

    private static String valueOrUnknown(String value) {
        return value == null ? "unknown" : value;
    }
}
