package mashup.client.command;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import mashup.client.dto.CharacterInformationDto;
import mashup.client.dto.MovieInformationDto;
import mashup.client.dto.WatchedMovieDto;
import mashup.client.gateway.MovieInformationGateway;
import mashup.client.gateway.MovieInformationNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandFactoryTest {

    private final List<WatchedMovieDto> addedMovies = new ArrayList<>();
    private final MovieInformationGateway matrixGateway = title -> {
        if (!"The Matrix".equals(title)) {
            throw new MovieInformationNotFoundException("Movie not found: " + title);
        }
        return new MovieInformationDto("The Matrix", 1999, List.of("Action", "Science Fiction"),
                "https://image.tmdb.org/t/p/w500/matrix.jpg", "2020-05-17", 9,
                List.of(new CharacterInformationDto("Neo", "Keanu Reeves", null, "1964-09-02", null,
                        "Beirut, Lebanon")));
    };
    private final CommandFactory commandFactory = new CommandFactory(matrixGateway, addedMovies::add);

    @Test
    void findCommandPrintsMovieInformation() throws InvalidCommandException {
        String output = run("find", "The Matrix");

        assertTrue(output.contains("The Matrix (1999)"));
        assertTrue(output.contains("Action, Science Fiction"));
        assertTrue(output.contains("9/10"));
        assertTrue(output.contains("Neo : Keanu Reeves"));
    }

    @Test
    void findCommandPrintsNotFoundMessageAndReportsFailure() throws InvalidCommandException {
        assertTrue(run("find", "Unknown").contains("Movie not found: Unknown"));

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        assertFalse(commandFactory.createCommand(new String[] {"find", "Unknown"}).execute(new PrintStream(buffer)));
    }

    @Test
    void addCommandSendsMovieAndPrintsConfirmation() throws InvalidCommandException {
        String output = run("add", "The Matrix", "1999", "2020-05-17", "9");

        assertEquals(List.of(new WatchedMovieDto("The Matrix", (short) 1999, "2020-05-17", (short) 9)), addedMovies);
        assertTrue(output.contains("Movie added: The Matrix"));
    }

    @Test
    void rejectsInvalidCommands() {
        assertThrows(InvalidCommandException.class, () -> commandFactory.createCommand(new String[0]));
        assertThrows(InvalidCommandException.class, () -> commandFactory.createCommand(new String[] {"delete"}));
        assertThrows(InvalidCommandException.class, () -> commandFactory.createCommand(new String[] {"find"}));
        assertThrows(InvalidCommandException.class,
                () -> commandFactory.createCommand(new String[] {"add", "The Matrix", "abc", "2020-05-17", "9"}));
        assertThrows(InvalidCommandException.class,
                () -> commandFactory.createCommand(new String[] {"add", "The Matrix", "1999", "17/05/2020", "9"}));
        assertThrows(InvalidCommandException.class,
                () -> commandFactory.createCommand(new String[] {"add", "The Matrix", "1999", "2020-05-17", "11"}));
        assertTrue(addedMovies.isEmpty());
    }

    private String run(String... args) throws InvalidCommandException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        commandFactory.createCommand(args).execute(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
