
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

class DestructuringParserTest {

    private void checkPattern(
            String input, boolean expectedValid) {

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

        parser.bindingPattern();

        boolean isValid =
                errors.errors().isEmpty()
                && parser.getNumberOfSyntaxErrors() == 0
                && tokens.LA(1) == Token.EOF;

        assertEquals(expectedValid, isValid,
                "Unexpected result for: " + input);
    }

    @ParameterizedTest
    @ValueSource(strings = {

        // Basic array patterns
        "[]",
        "[a]",
        "[a, b]",
        "[a, b, c]",

        // Trailing commas and elisions
        "[a,]",
        "[,]",
        "[,,]",
        "[,a]",
        "[a,,c]",

        // Default values
        "[a = 10]",
        "[a = 10, b = 20]",

        // Rest elements
        "[...rest]",
        "[a, ...rest]",
        "[a, b, ...rest]",

        // Nested patterns
        "[a, [b, c]]",
        "[[a], [b, c]]",
        "[{name, age}]",
        "[a, {name: userName}]",

        // Nested defaults and rest
        "[[a, b] = []]",
        "[...[a, b]]"
    })
    void validArrayPatterns(String input) {

        checkPattern(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[",
        "]",
        "[a, b",
        "[1, 2]",
        "[a, 20]",
        "[a b]",
        "[a; b]",
        "[...]",
        "[...rest, a]",
        "[...rest,]",
        "[...a, ...b]",
        "[...rest = arr]",
        "[a =]",
        "[true]",
        "[null]"
    })
    void invalidArrayPatterns(String input) {

        checkPattern(input, false);
    }

    @ParameterizedTest
    @ValueSource(strings = {

        // Basic object patterns
        "{}",
        "{name}",
        "{name, age}",
        "{name, age,}",

        // Renaming
        "{name: userName}",
        "{age: userAge}",

        // Default values
        "{age = 18}",
        "{age: userAge = 18}",

        // Different property names
        "{\"name\": userName}",
        "{123: value}",
        "{class: className}",
        "{[key]: value}",

        // Rest properties
        "{...rest}",
        "{name, ...rest}",
        "{name, age, ...rest}",

        // Nested patterns
        "{user: {name, age}}",
        "{items: [a, b]}",
        "{user: {name: userName}}",

        // Mixed patterns
        "{name, age = 18, ...rest}",
        "{items: [a, ...rest]}"
    })
    void validObjectPatterns(String input) {

        checkPattern(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{",
        "}",
        "{name:",
        "{name:}",
        "{age: 20}",
        "{name age}",
        "{name,,age}",
        "{,}",
        "{...}",
        "{...rest, name}",
        "{...rest,}",
        "{...rest = obj}",
        "{...{name}}",
        "{name =}",
        "{class}"
    })
    void invalidObjectPatterns(String input) {

        checkPattern(input, false);
    }

    @Test
    void arrayBindingParseTree() {

        JavaScriptLexer lexer =
                LexerFactory.create("[a, b]");

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        JavaScriptParser.BindingPatternContext tree =
                parser.bindingPattern();

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(
            "(bindingPattern (arrayBindingPattern [ "
            + "(bindingElement (bindingTarget "
            + "(bindingIdentifier (nonStrictClassicIdentifier a)))) , "
            + "(bindingElement (bindingTarget "
            + "(bindingIdentifier (nonStrictClassicIdentifier b)))) ]))",
            tree.toStringTree(parser)
        );
    }

    @Test
    void objectBindingParseTree() {

        JavaScriptLexer lexer =
                LexerFactory.create("{name: userName}");

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        JavaScriptParser.BindingPatternContext tree =
                parser.bindingPattern();

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(
            "(bindingPattern (objectBindingPattern { "
            + "(bindingProperty "
            + "(propertyName (identifierName name)) : "
            + "(bindingElement (bindingTarget "
            + "(bindingIdentifier (nonStrictClassicIdentifier userName))))) }))",
            tree.toStringTree(parser)
        );
    }


    @ParameterizedTest
    @ValueSource(strings = {
        "[,,...rest]",
        "[a = 0n, b = 08]",
        "[a = {}, b = []]",
        "[...[a, ...rest]]",
        "[...{length}]",
        "[{name = \"Unknown\"}, ...rest]",
        "[[a = 10], {b = 20}]",
        "{class: value, return: result}",
        "{[true]: value}",
        "{123n: value}",
        "{name = null, ...rest}",
        "{items: [a, b] = []}",
        "{user: {name} = {}}",
        "{a: first, a: second}"
    })
    void validDestructuringEdgeCases(String input) {
        checkPattern(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[...rest,,]",
        "[...rest, ...other]",
        "[...[a] = []]",
        "[a = 123\u00E9]",
        "[...123]",
        "{...rest,,}",
        "{...rest, age}",
        "{...rest = {}}",
        "{...[a, b]}",
        "{true}",
        "{123}",
        "{[key]}",
        "{age: false}",
        "{age: userAge =}"
    })
    void invalidDestructuringEdgeCases(String input) {
        checkPattern(input, false);
    }

}
