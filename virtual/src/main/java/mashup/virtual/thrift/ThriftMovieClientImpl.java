package mashup.virtual.thrift;

import org.apache.thrift.TException;
import org.apache.thrift.protocol.TBinaryProtocol;
import org.apache.thrift.transport.TSocket;
import org.apache.thrift.transport.TTransport;

import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.MovieService;
import mashup.thrift.generated.ServiceMovieNotFoundException;
import mashup.virtual.service.ThriftServiceUnavailableException;

public class ThriftMovieClientImpl implements ThriftMovieClient {

    private final String host;
    private final int port;

    public ThriftMovieClientImpl(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @Override
    public MovieDto findMovieByTitle(String title) throws ServiceMovieNotFoundException {
        try (TTransport transport = new TSocket(host, port)) {
            transport.open();
            return new MovieService.Client(new TBinaryProtocol(transport)).findMovieByTitle(title);
        } catch (ServiceMovieNotFoundException e) {
            throw e;
        } catch (TException e) {
            throw new ThriftServiceUnavailableException(
                    "Thrift movie service unreachable at " + host + ":" + port, e);
        }
    }
}
