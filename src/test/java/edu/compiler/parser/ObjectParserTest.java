
package edu.compiler.parser;

import edu.compiler.lexer.JavaScriptParser;
import edu.compiler.lexer.JavaScriptLexer;
import edu.compiler.lexer.LexerFactory;
import edu.compiler.errors.LexicalErrorCollector;

import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObjectParserTest {

    private void checkObject(String input, boolean expectedValid) {

        LexicalErrorCollector errors =
                new LexicalErrorCollector();

        JavaScriptLexer lexer =
                LexerFactory.create(input);

        lexer.addErrorListener(errors);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        tokens.fill();

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        parser.removeErrorListeners();

        parser.objectLiteral();

        boolean isValid =
                errors.errors().isEmpty()
                && parser.getNumberOfSyntaxErrors() == 0
                && tokens.LA(1) == Token.EOF;

        assertEquals(expectedValid, isValid,
                "Unexpected result for: " + input);
    }

    @ParameterizedTest
    @ValueSource(strings = {

        // Empty object
        "{}",

        // Normal properties
        "{name: \"Ali\"}",
        "{age: 20}",
        "{active: true}",
        "{value: null}",

        // Multiple properties
        "{name: \"Ali\", age: 20}",
        "{a: 1, b: 2, c: 3}",

        // String property names
        "{\"first name\": \"Ali\"}",
        "{'last name': \"Ahmad\"}",

        // Numeric property names
        "{123: \"value\"}",
        "{0xFF: 255}",

        // Keyword property names
        "{class: 10}",
        "{true: 1, null: 2}",

        // Shorthand properties
        "{name}",
        "{name, age}",

        // Computed property names
        "{[key]: value}",
        "{[123]: \"number\"}",

        // Nested objects
        "{user: {name: \"Ali\"}}",
        "{a: {b: {c: 1}}}",

        // Arrays and objects together
        "{items: [1, 2, 3]}",
        "{items: [{id: 1}, {id: 2}]}",

        // Object spread
        "{...obj}",
        "{...obj, age: 20}",
        "{...first, ...second}",
        "{...{a: 1}}",

        // Trailing commas
        "{a: 1,}",
        "{a, b,}",

        // Mixed properties
        "{name, age: 20, ...obj, [key]: value}"
    })
    void validObjects(String input) {

        checkObject(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{",
        "}",
        "{name:",
        "{name:}",
        "{: 20}",
        "{name: \"Ali\" age: 20}",
        "{a: 1,, b: 2}",
        "{,}",
        "{,,}",
        "{...}",
        "{..., a: 1}",
        "{[key]:}",
        "{[]: 20}",
        "{[key: 20}",
        "{user: {age: 20}",
        "{age: 0b102}",
        "{age: 1__000}",
        "{a: 1} {b: 2}",
        "{a: 1; b: 2}",
        "{class}"
    })
    void invalidObjects(String input) {

        checkObject(input, false);
    }

    @Test
    void simpleObjectParseTree() {

        JavaScriptLexer lexer =
                LexerFactory.create("{age: 20}");

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        JavaScriptParser.ObjectLiteralContext tree =
                parser.objectLiteral();

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(
            "(objectLiteral { "
            + "(objectProperty "
            + "(propertyName (identifierName age)) "
            + ": (expression (primaryExpression (numericLiteral 20)))) })",
            tree.toStringTree(parser)
        );
    }

    @Test
    void nestedObjectParseTree() {

        JavaScriptLexer lexer =
                LexerFactory.create("{a: {b: 1}}");

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        JavaScriptParser.ObjectLiteralContext tree =
                parser.objectLiteral();

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(
            "(objectLiteral { "
            + "(objectProperty "
            + "(propertyName (identifierName a)) : "
            + "(expression (primaryExpression (objectLiteral { "
            + "(objectProperty "
            + "(propertyName (identifierName b)) : "
            + "(expression (primaryExpression (numericLiteral 1)))) })))) })",
            tree.toStringTree(parser)
        );
    }


    @ParameterizedTest
    @ValueSource(strings = {
        "{if: 1, else: 2}",
        "{return: 10}",
        "{123n: 10}",
        "{0123: 1, 08: 2}",
        "{'': 1}",
        "{café: 20}",
        "{\u0627\u0633\u0645: 10}",
        "{[true]: 1}",
        "{[null]: 2}",
        "{...obj,}",
        "{...{}, ...other}",
        "{a: [], b: {}}",
        "{a: [{b: [1, 2]}]}",
        "{a: 1, a: 2}"
    })
    void validObjectEdgeCases(String input) {
        checkObject(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{...obj,,}",
        "{...obj ...other}",
        "{123}",
        "{\"name\"}",
        "{[key]}",
        "{name:: 10}",
        "{a: 123\u00E9}",
        "{a: 1e+3abc}",
        "{true}",
        "{null}"
    })
    void invalidObjectEdgeCases(String input) {
        checkObject(input, false);
    }

}
