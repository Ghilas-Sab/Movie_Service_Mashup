package mashup.virtual.dto;

import java.util.Objects;

import mashup.tmdb.dto.MovieInfoDto;

public class VirtualServiceMovieDTO extends MovieInfoDto {

    private final String visualisationDate;
    private final int points;

    public VirtualServiceMovieDTO(MovieInfoDto movieInfo, String visualisationDate, int points) {
        super(movieInfo.getTitle(), movieInfo.getGenres(), movieInfo.getPosterUrl(), movieInfo.getYear(),
                movieInfo.getCharacters());
        this.visualisationDate = visualisationDate;
        this.points = points;
    }

    public String getVisualisationDate() {
        return visualisationDate;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VirtualServiceMovieDTO that)) return false;
        return super.equals(o)
                && points == that.points
                && Objects.equals(visualisationDate, that.visualisationDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), visualisationDate, points);
    }

    @Override
    public String toString() {
        return "VirtualServiceMovieDTO{" +
                "movieInfo=" + super.toString() +
                ", visualisationDate='" + visualisationDate + '\'' +
                ", points=" + points +
                '}';
    }
}
