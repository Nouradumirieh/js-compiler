package edu.compiler.parser;

import edu.compiler.lexer.LexerFactory;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.List;

/** Runs the generated parser and returns syntax diagnostics without printing them. */
public final class SyntaxAnalyzer {

    public List<SyntaxError> analyze(String source) {
        var lexer = LexerFactory.create(source);
        var parser = new JavaScriptParser(new CommonTokenStream(lexer));
        var listener = new CollectingErrorListener();
        parser.removeErrorListeners();
        parser.addErrorListener(listener);
        parser.program();
        return List.copyOf(listener.errors);
    }

    private static final class CollectingErrorListener extends BaseErrorListener {
        private final List<SyntaxError> errors = new ArrayList<>();

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine, String message,
                                RecognitionException exception) {
            errors.add(new SyntaxError(line, charPositionInLine, message));
        }
    }
}
