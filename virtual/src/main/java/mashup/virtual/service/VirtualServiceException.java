package mashup.virtual.service;

public abstract class VirtualServiceException extends RuntimeException {

    protected VirtualServiceException(String message) {
        super(message);
    }

    protected VirtualServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
