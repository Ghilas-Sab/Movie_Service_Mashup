package mashup.client.gateway;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.transport.TSocket;
import org.apache.thrift.transport.TTransport;

import mashup.client.dto.WatchedMovieDto;
import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.MovieService;

public class ThriftMovieRegistrationGateway implements MovieRegistrationGateway {

    private final String host;
    private final int port;

    public ThriftMovieRegistrationGateway(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public void addMovie(WatchedMovieDto movie) {
        MovieDto movieDto = new MovieDto(movie.title(), movie.year(), movie.visualisationDate(), movie.points());
        try (TTransport transport = new TSocket(host, port)) {
            transport.open();
            new MovieService.Client(new TBinaryProtocol(transport)).addMovie(movieDto);
        } catch (TException e) {
            throw new GatewayException("Thrift movie service call failed at " + host + ":" + port, e);
        }
    }
}
