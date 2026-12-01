package mashup.virtual.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import mashup.virtual.dto.VirtualServiceMovieDTO;
import mashup.virtual.service.VirtualMoviesInformationService;

@RestController
public class VirtualMoviesInformationController {

    private final VirtualMoviesInformationService virtualMoviesInformationService;

    public VirtualMoviesInformationController(VirtualMoviesInformationService virtualMoviesInformationService) {
        this.virtualMoviesInformationService = virtualMoviesInformationService;
    }

    @GetMapping("/movies")
    public VirtualServiceMovieDTO findMovieInformation(@RequestParam String title) {
        return virtualMoviesInformationService.findMovieInformation(title);
    }
}
