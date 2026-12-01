package mashup.client.gateway;

import mashup.client.dto.MovieInformationDto;

public interface MovieInformationGateway {

    MovieInformationDto findMovieInformation(String title) throws MovieInformationNotFoundException;
}
