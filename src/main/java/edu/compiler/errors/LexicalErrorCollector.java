package edu.compiler.errors;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Adapter between ANTLR's error reporting and our own LexicalError type.
 *
 * ANTLR calls syntaxError() whenever the lexer meets text no rule can match. We only collect
 * the error here: printing is the report package's job. This is the only class that translates
 * ANTLR errors, so ANTLR's error API never leaks into the rest of the code.
 *
 * For a lexer, (line, charPositionInLine) is where the failed token started.
 */
public final class LexicalErrorCollector extends BaseErrorListener {

    private final List<LexicalError> errors = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg, RecognitionException e) {
        errors.add(LexicalError.of(ErrorKind.INVALID_TOKEN, line, charPositionInLine));
    }

    public List<LexicalError> errors() {
        return Collections.unmodifiableList(errors);
    }
}
