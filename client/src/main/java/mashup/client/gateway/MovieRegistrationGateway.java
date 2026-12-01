package mashup.client.gateway;

import mashup.client.dto.WatchedMovieDto;

public interface MovieRegistrationGateway {

    void addMovie(WatchedMovieDto movie);
}
