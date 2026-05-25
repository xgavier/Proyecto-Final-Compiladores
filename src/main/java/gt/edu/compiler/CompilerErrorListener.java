package gt.edu.compiler;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.List;

public class CompilerErrorListener extends BaseErrorListener {
    private final String phaseName;
    private final List<String> errors = new ArrayList<>();

    public CompilerErrorListener(String phaseName) {
        this.phaseName = phaseName;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {
        errors.add(phaseName + " línea " + line + ":" + charPositionInLine + " -> " + msg);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public List<String> getErrors() {
        return errors;
    }
}
