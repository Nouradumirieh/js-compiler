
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

class ArrayParserTest {

    private void checkArray(String input, boolean expectedValid) {

        LexicalErrorCollector errors =
                new LexicalErrorCollector();

        JavaScriptLexer lexer =
                LexerFactory.create(input);

        lexer.addErrorListener(errors);

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        // Collect lexical errors from the entire input.
        tokens.fill();

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        parser.removeErrorListeners();

        parser.arrayLiteral();

        boolean isValid =
                errors.errors().isEmpty()
                && parser.getNumberOfSyntaxErrors() == 0
                && tokens.LA(1) == Token.EOF;

        assertEquals(expectedValid, isValid,
                "Unexpected result for: " + input);
    }

    @ParameterizedTest
    @ValueSource(strings = {

        // Empty arrays
        "[]",

        // Numeric elements
        "[1]",
        "[1, 2, 3]",
        "[3.14, 0xFF, 123n]",

        // Different element types
        "[true, false, null]",
        "[\"hello\", 'world']",
        "[1, \"hello\", true, x]",

        // Nested arrays
        "[[]]",
        "[[1, 2], [3, 4]]",
        "[[[1]]]",

        // Trailing commas
        "[1,]",
        "[1, 2, 3,]",

        // Elisions
        "[,]",
        "[,,]",
        "[,1]",
        "[1,,3]",
        "[1,,]",

        // Spread elements
        "[...arr]",
        "[1, ...arr, 4]",
        "[...arr1, ...arr2]",
        "[...[1, 2]]"
    })
    void validArrays(String input) {

        checkArray(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[",
        "]",
        "[1, 2",
        "1, 2]",
        "[1 2]",
        "[1; 2]",
        "[...]",
        "[..., 1]",
        "[...arr ...other]",
        "[[1, 2]",
        "[0b102]",
        "[1__000]",
        "[12.5n]",
        "[] []",
        "[1]]"
    })
    void invalidArrays(String input) {

        checkArray(input, false);
    }

    @Test
    void nestedArrayParseTree() {

        JavaScriptLexer lexer =
                LexerFactory.create("[[1]]");

        CommonTokenStream tokens =
                new CommonTokenStream(lexer);

        JavaScriptParser parser =
                new JavaScriptParser(tokens);

        JavaScriptParser.ArrayLiteralContext tree =
                parser.arrayLiteral();

        assertEquals(0, parser.getNumberOfSyntaxErrors());

        assertEquals(Token.EOF, tokens.LA(1));

        assertEquals(
            "(arrayLiteral [ (arrayElement "
            + "(expression (primaryExpression (arrayLiteral [ "
            + "(arrayElement (expression (primaryExpression "
            + "(numericLiteral 1)))) ])))) ])",
            tree.toStringTree(parser)
        );
    }


    @ParameterizedTest
    @ValueSource(strings = {
        "[,,,]",
        "[,,1,,2,,]",
        "[...arr,]",
        "[...arr,,]",
        "[,...arr]",
        "[...arr,,...other]",
        "[...[]]",
        "[[], [], []]",
        "[{}, {a: 1}]",
        "[1, {items: [2, 3]}, ...arr]",
        "[0n, 0xFFn, .5]",
        "[0123, 08, 007]"
    })
    void validArrayEdgeCases(String input) {
        checkArray(input, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "[...,...arr]",
        "[......arr]",
        "[...arr 1]",
        "[1, ...]",
        "[1,,2 3]",
        "[[1], [2]",
        "[123\u00E9]",
        "[1e+3abc]"
    })
    void invalidArrayEdgeCases(String input) {
        checkArray(input, false);
    }

}
