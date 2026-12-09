package edu.compiler.lexer;

import org.antlr.v4.runtime.CharStreams;

/**
 * The one place that builds the generated JavaScriptLexer from source text.
 *
 * The lexer comes without ANTLR's default error listener (which prints to the console), so each
 * caller decides how errors are handled. The future parser phase will call this method too, so
 * the lexer is set up the same way for everyone.
 */
public final class LexerFactory {

    private LexerFactory() {
    }

    public static JavaScriptLexer create(String source) {
        JavaScriptLexer lexer = new JavaScriptLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        return lexer;
    }
}
