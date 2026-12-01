package mashup.virtual.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import mashup.tmdb.MovieInformationClient;
import mashup.tmdb.MovieInformationClientFactory;
import mashup.virtual.service.VirtualMoviesInformationService;
import mashup.virtual.service.VirtualMoviesInformationServiceImpl;
import mashup.virtual.thrift.ThriftMovieClient;
import mashup.virtual.thrift.ThriftMovieClientImpl;

@Configuration
public class VirtualServiceConfiguration {

    @Bean
    public MovieInformationClient movieInformationClient() {
        return MovieInformationClientFactory.getClient();
    }

    @Bean
    public ThriftMovieClient thriftMovieClient(@Value("${thrift.host}") String host,
                                               @Value("${thrift.port}") int port) {
        return new ThriftMovieClientImpl(host, port);
    }

    @Bean
    public VirtualMoviesInformationService virtualMoviesInformationService(
            ThriftMovieClient thriftMovieClient, MovieInformationClient movieInformationClient) {
        return new VirtualMoviesInformationServiceImpl(thriftMovieClient, movieInformationClient);
    }
}
