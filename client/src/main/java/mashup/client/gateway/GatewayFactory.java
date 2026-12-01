package mashup.client.gateway;

public final class GatewayFactory {

    private static final String VIRTUAL_SERVICE_URL_ENV_VAR = "VIRTUAL_SERVICE_URL";
    private static final String THRIFT_HOST_ENV_VAR = "THRIFT_HOST";
    private static final String THRIFT_PORT_ENV_VAR = "THRIFT_PORT";
    private static final String DEFAULT_VIRTUAL_SERVICE_URL = "http://localhost:8080";
    private static final String DEFAULT_THRIFT_HOST = "localhost";
    private static final String DEFAULT_THRIFT_PORT = "9090";

    private static final GatewayFactory INSTANCE = new GatewayFactory();

    private final MovieInformationGateway movieInformationGateway;
    private final MovieRegistrationGateway movieRegistrationGateway;

    private GatewayFactory() {
        this.movieInformationGateway = new RestMovieInformationGateway(
                env(VIRTUAL_SERVICE_URL_ENV_VAR, DEFAULT_VIRTUAL_SERVICE_URL));
        this.movieRegistrationGateway = new ThriftMovieRegistrationGateway(
                env(THRIFT_HOST_ENV_VAR, DEFAULT_THRIFT_HOST),
                Integer.parseInt(env(THRIFT_PORT_ENV_VAR, DEFAULT_THRIFT_PORT)));
    }

    public static MovieInformationGateway getMovieInformationGateway() {
        return INSTANCE.movieInformationGateway;
    }

    public static MovieRegistrationGateway getMovieRegistrationGateway() {
        return INSTANCE.movieRegistrationGateway;
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
