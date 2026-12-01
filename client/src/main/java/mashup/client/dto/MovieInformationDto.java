package mashup.client.dto;

import java.util.List;

public record MovieInformationDto(String title, int year, List<String> genres, String posterUrl,
                                  String visualisationDate, int points,
                                  List<CharacterInformationDto> characters) {
}
