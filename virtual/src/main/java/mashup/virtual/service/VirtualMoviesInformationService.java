package mashup.virtual.service;

import mashup.virtual.dto.VirtualServiceMovieDTO;

public interface VirtualMoviesInformationService {

    VirtualServiceMovieDTO findMovieInformation(String title);
}
