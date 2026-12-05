package mashup.client;

import mashup.client.command.CommandFactory;
import mashup.client.command.InvalidCommandException;
import mashup.client.gateway.GatewayException;
import mashup.client.gateway.GatewayFactory;

public class MovieClientApplication {

    private static final int EXIT_USAGE_ERROR = 2;
    private static final int EXIT_FAILURE = 1;

    public static void main(String[] args) {
        CommandFactory commandFactory = new CommandFactory(
                GatewayFactory.getMovieInformationGateway(), GatewayFactory.getMovieRegistrationGateway());
        try {
            if (!commandFactory.createCommand(args).execute(System.out)) {
                System.exit(EXIT_FAILURE);
            }
        } catch (InvalidCommandException e) {
            System.err.println(e.getMessage());
            System.err.println(CommandFactory.USAGE);
            System.exit(EXIT_USAGE_ERROR);
        } catch (GatewayException e) {
            System.err.println(e.getMessage());
            System.exit(EXIT_FAILURE);
        }
    }
}
