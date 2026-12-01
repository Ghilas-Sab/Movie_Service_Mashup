package mashup.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

final class MovieCatalogLoader {

    private static final String CATALOG_RESOURCE = "/movies.json";

    private MovieCatalogLoader() {
    }

    static void load(MovieModel model) {
        try (InputStream stream = MovieCatalogLoader.class.getResourceAsStream(CATALOG_RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("Missing movie catalog resource: " + CATALOG_RESOURCE);
            }
            Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8);
            for (CatalogEntry entry : new Gson().fromJson(reader, CatalogEntry[].class)) {
                model.addMovie(entry.title, entry.year, LocalDate.parse(entry.visualisationInfo.date),
                        (short) Math.round(entry.visualisationInfo.rating));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read movie catalog resource: " + CATALOG_RESOURCE, e);
        }
    }

    private static class CatalogEntry {
        String title;
        short year;
        @SerializedName("visualisationinfo")
        CatalogVisualisationInfo visualisationInfo;
    }

    private static class CatalogVisualisationInfo {
        String date;
        double rating;
    }
}
