package mashup.client.gateway;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import mashup.client.dto.MovieInformationDto;

public class RestMovieInformationGateway implements MovieInformationGateway {

    private static final int HTTP_OK = 200;
    private static final int HTTP_NOT_FOUND = 404;

    private final String baseUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public RestMovieInformationGateway(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newHttpClient();
        this.gson = new Gson();
    }

    @Override
    public MovieInformationDto findMovieInformation(String title) throws MovieInformationNotFoundException {
        HttpResponse<String> response = get(buildUri(title));
        if (response.statusCode() == HTTP_NOT_FOUND) {
            throw new MovieInformationNotFoundException(errorDetail(response, "Movie not found: " + title));
        }
        if (response.statusCode() != HTTP_OK) {
            throw new GatewayException(errorDetail(response,
                    "Virtual movie service answered with status " + response.statusCode()));
        }
        try {
            return gson.fromJson(response.body(), MovieInformationDto.class);
        } catch (JsonSyntaxException e) {
            throw new GatewayException("Unreadable answer from the virtual movie service", e);
        }
    }

    private URI buildUri(String title) {
        return URI.create(baseUrl + "/movies?title=" + URLEncoder.encode(title, StandardCharsets.UTF_8));
    }

    private HttpResponse<String> get(URI uri) {
        try {
            return httpClient.send(HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new GatewayException("Virtual movie service unreachable at " + baseUrl, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GatewayException("Interrupted while calling the virtual movie service", e);
        }
    }

    private String errorDetail(HttpResponse<String> response, String fallback) {
        try {
            ErrorResponse error = gson.fromJson(response.body(), ErrorResponse.class);
            return error != null && error.detail != null ? error.detail : fallback;
        } catch (JsonSyntaxException e) {
            return fallback;
        }
    }

    private static class ErrorResponse {
        String detail;
    }
}
