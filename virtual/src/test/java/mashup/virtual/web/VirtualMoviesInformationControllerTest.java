package mashup.virtual.web;

import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import mashup.tmdb.dto.MovieInfoDto;
import mashup.virtual.dto.VirtualServiceMovieDTO;
import mashup.virtual.service.InvalidTitleException;
import mashup.virtual.service.TMDbServiceException;
import mashup.virtual.service.ThriftServiceUnavailableException;
import mashup.virtual.service.VirtualMovieNotFoundException;
import mashup.virtual.service.VirtualMoviesInformationService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VirtualMoviesInformationController.class)
class VirtualMoviesInformationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VirtualMoviesInformationService virtualMoviesInformationService;

    @Test
    void returnsCombinedMovieInformation() throws Exception {
        MovieInfoDto movieInfo = new MovieInfoDto("The Matrix", List.of("Action"),
                URI.create("https://image.tmdb.org/t/p/w500/matrix.jpg").toURL(), 1999, List.of());
        when(virtualMoviesInformationService.findMovieInformation("The Matrix"))
                .thenReturn(new VirtualServiceMovieDTO(movieInfo, "2020-05-17", 9));

        mockMvc.perform(get("/movies").param("title", "The Matrix"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Matrix"))
                .andExpect(jsonPath("$.year").value(1999))
                .andExpect(jsonPath("$.genres[0]").value("Action"))
                .andExpect(jsonPath("$.posterUrl").value("https://image.tmdb.org/t/p/w500/matrix.jpg"))
                .andExpect(jsonPath("$.visualisationDate").value("2020-05-17"))
                .andExpect(jsonPath("$.points").value(9));
    }

    @Test
    void missingTitleParameterIsBadRequest() throws Exception {
        mockMvc.perform(get("/movies"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Missing request parameter: title"));
    }

    @Test
    void invalidTitleIsBadRequest() throws Exception {
        when(virtualMoviesInformationService.findMovieInformation(" "))
                .thenThrow(new InvalidTitleException("empty"));

        mockMvc.perform(get("/movies").param("title", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void unknownMovieIsNotFound() throws Exception {
        when(virtualMoviesInformationService.findMovieInformation("Unknown"))
                .thenThrow(new VirtualMovieNotFoundException("Unknown", null));

        mockMvc.perform(get("/movies").param("title", "Unknown")).andExpect(status().isNotFound());
    }

    @Test
    void tmdbFailureIsBadGateway() throws Exception {
        when(virtualMoviesInformationService.findMovieInformation("The Matrix"))
                .thenThrow(new TMDbServiceException("TMDb down", null));

        mockMvc.perform(get("/movies").param("title", "The Matrix")).andExpect(status().isBadGateway());
    }

    @Test
    void thriftFailureIsServiceUnavailable() throws Exception {
        when(virtualMoviesInformationService.findMovieInformation("The Matrix"))
                .thenThrow(new ThriftServiceUnavailableException("Thrift down", null));

        mockMvc.perform(get("/movies").param("title", "The Matrix")).andExpect(status().isServiceUnavailable());
    }
}
