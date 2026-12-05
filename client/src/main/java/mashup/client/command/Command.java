package mashup.client.command;

import java.io.PrintStream;

public interface Command {

    boolean execute(PrintStream out);
}
