package mashup.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class MovieModelFactoryTest {

    @Test
    void getModelAlwaysReturnsTheSameInstance() {
        assertSame(MovieModelFactory.getModel(), MovieModelFactory.getModel());
    }

    @Test
    void modelIsPopulatedFromTheMovieCatalog() throws MovieNotFoundException {
        Movie movie = MovieModelFactory.getModel().findMovieByTitle("The Godfather");

        assertEquals(1972, movie.getYear());
        assertEquals(LocalDate.of(2025, 1, 14), movie.getVisualisationInfo().get(0).getVisualisationDate());
        assertEquals(7, movie.getVisualisationInfo().get(0).getPunctuation());
    }
}
