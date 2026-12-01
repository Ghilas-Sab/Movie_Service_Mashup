package mashup.virtual.service;

public class ThriftServiceUnavailableException extends VirtualServiceException {

    public ThriftServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
