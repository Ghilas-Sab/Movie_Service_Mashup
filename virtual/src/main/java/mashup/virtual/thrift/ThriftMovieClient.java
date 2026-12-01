package mashup.virtual.thrift;

import mashup.thrift.generated.MovieDto;
import mashup.thrift.generated.ServiceMovieNotFoundException;

public interface ThriftMovieClient {

    MovieDto findMovieByTitle(String title) throws ServiceMovieNotFoundException;
}
