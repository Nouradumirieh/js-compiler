
package edu.compiler.parser;

import edu.compiler.lexer.JavaScriptParser;
import edu.compiler.lexer.JavaScriptLexer;
import edu.compiler.lexer.LexerFactory;
import edu.compiler.errors.LexicalErrorCollector;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class NumericParserTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "0",
        "123",
        "1_000",
        "3.14",
        ".5",
        "5.",
        "1e3",
        "1.2e+3",
        "1e-3",
        "0xFF",
        "0xAB_CD",
        "0o77",
        "0o7_5",
        "0b1010",
        "0b10_01",
        "123n",
        "1_000n",
        "0xFFn",
        "0o77n",
        "0b101n",
        "0123",
        "08"
    })
    void validNumericLiterals(String input) {

        LexicalErrorCollector errors =
                new LexicalErrorCollector();

        JavaScriptLexer lexer =
                LexerFactory.create(input);

        lexer.addErrorListener(errors);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        parser.removeErrorListeners();

        JavaScriptParser.NumericLiteralContext tree =
                parser.numericLiteral();

        assertTrue(errors.errors().isEmpty());

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(input, tree.getText());

        assertEquals(
                "(numericLiteral " + input + ")",
                tree.toStringTree(parser)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "hello",
        "true",
        "false",
        "null",
        "\"123\"",
        "0b102",
        "1__000",
        "12.5n",
        "1e+",
        "0xGG",
        "123 456",
        "1 + 2"
    })
    void invalidNumericLiterals(String input) {

        LexicalErrorCollector errors =
                new LexicalErrorCollector();

        JavaScriptLexer lexer =
                LexerFactory.create(input);

        lexer.addErrorListener(errors);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        parser.removeErrorListeners();

        parser.numericLiteral();

        boolean hasLexicalError =
                !errors.errors().isEmpty();

        boolean hasSyntaxError =
                parser.getNumberOfSyntaxErrors() > 0;

        boolean hasRemainingTokens =
                tokens.LA(1) != Token.EOF;

        assertTrue(
                hasLexicalError ||
                hasSyntaxError ||
                hasRemainingTokens,
                "Invalid numeric literal: " + input
        );
    }
}
