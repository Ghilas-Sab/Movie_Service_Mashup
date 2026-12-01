package mashup.client.command;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import mashup.client.dto.WatchedMovieDto;
import mashup.client.gateway.MovieInformationGateway;
import mashup.client.gateway.MovieRegistrationGateway;

public class CommandFactory {

    public static final String USAGE = """
            Usage:
              find <title>
              add <title> <year> <visualisationDate yyyy-MM-dd> <points 0-10>""";

    private static final String FIND_COMMAND = "find";
    private static final String ADD_COMMAND = "add";
    private static final int MAX_POINTS = 10;

    private final MovieInformationGateway movieInformationGateway;
    private final MovieRegistrationGateway movieRegistrationGateway;

    public CommandFactory(MovieInformationGateway movieInformationGateway,
                          MovieRegistrationGateway movieRegistrationGateway) {
        this.movieInformationGateway = movieInformationGateway;
        this.movieRegistrationGateway = movieRegistrationGateway;
    }

    public Command createCommand(String[] args) throws InvalidCommandException {
        if (args.length == 0) {
            throw new InvalidCommandException("Missing command");
        }
        return switch (args[0]) {
            case FIND_COMMAND -> createFindCommand(args);
            case ADD_COMMAND -> createAddCommand(args);
            default -> throw new InvalidCommandException("Unknown command: " + args[0]);
        };
    }

    private Command createFindCommand(String[] args) throws InvalidCommandException {
        if (args.length != 2 || args[1].isBlank()) {
            throw new InvalidCommandException("find expects exactly one non-empty title");
        }
        return new FindMovieInformationCommand(movieInformationGateway, args[1]);
    }

    private Command createAddCommand(String[] args) throws InvalidCommandException {
        if (args.length != 5 || args[1].isBlank()) {
            throw new InvalidCommandException("add expects a title, a year, a date and a score");
        }
        WatchedMovieDto movie = new WatchedMovieDto(args[1], parseYear(args[2]), parseDate(args[3]),
                parsePoints(args[4]));
        return new AddMovieCommand(movieRegistrationGateway, movie);
    }

    private static short parseYear(String value) throws InvalidCommandException {
        try {
            short year = Short.parseShort(value);
            if (year <= 0) {
                throw new InvalidCommandException("Invalid year: " + value);
            }
            return year;
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Invalid year: " + value);
        }
    }

    private static String parseDate(String value) throws InvalidCommandException {
        try {
            return LocalDate.parse(value).toString();
        } catch (DateTimeParseException e) {
            throw new InvalidCommandException("Invalid date (expected yyyy-MM-dd): " + value);
        }
    }

    private static short parsePoints(String value) throws InvalidCommandException {
        try {
            short points = Short.parseShort(value);
            if (points < 0 || points > MAX_POINTS) {
                throw new InvalidCommandException("The score must be between 0 and " + MAX_POINTS + ": " + value);
            }
            return points;
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Invalid score: " + value);
        }
    }
}
