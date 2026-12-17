package edu.compiler.parser;

import edu.compiler.lexer.JavaScriptParser;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 * The one place that builds the generated JavaScriptParser, like LexerFactory does for the lexer.
 *
 * ANTLR's default listener prints errors to the console; it is removed so the caller decides how
 * errors are collected (SyntaxErrorCollector).
 */
public final class ParserFactory {

    private ParserFactory() {
    }

    public static JavaScriptParser create(CommonTokenStream tokens) {
        JavaScriptParser parser = new JavaScriptParser(tokens);
        parser.removeErrorListeners();
        return parser;
    }
}
