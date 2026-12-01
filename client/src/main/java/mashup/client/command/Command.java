package mashup.client.command;

import java.io.PrintStream;

public interface Command {

    void execute(PrintStream out);
}
