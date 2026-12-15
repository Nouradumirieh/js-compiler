
package edu.compiler.lexer;

import edu.compiler.model.LexicalAnalysisResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class NumericLexerTest {

    private final LexicalAnalyzer analyzer =
            new LexicalAnalyzer();

    @ParameterizedTest
    @CsvSource({
        "0, INTEGER",
        "123, INTEGER",
        "1_000, INTEGER",
        "3.14, FLOAT",
        ".5, FLOAT",
        "5., FLOAT",
        "1e3, FLOAT",
        "1.2e+3, FLOAT",
        "1e-3, FLOAT",
        "0xFF, HEX_NUMBER",
        "0xAB_CD, HEX_NUMBER",
        "0o77, OCTAL_NUMBER",
        "0o7_5, OCTAL_NUMBER",
        "0b1010, BINARY_NUMBER",
        "0b10_01, BINARY_NUMBER",
        "123n, BIGINT",
        "1_000n, BIGINT",
        "0xFFn, BIGINT",
        "0o77n, BIGINT",
        "0b101n, BIGINT",
        "0123, LEGACY_OCTAL",
        "08, LEGACY_DECIMAL"
    })
    void validNumbers(String input, String expectedToken) {

        LexicalAnalysisResult result = analyzer.analyze(input);

        assertTrue(result.errors().isEmpty(),
                "Unexpected error: " + input);

        assertEquals(1, result.tokens().size());

        assertEquals(input,
                result.tokens().get(0).lexeme());

        assertEquals(expectedToken,
                result.tokens().get(0).tokenName());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "0b102",
        "0b",
        "0o89",
        "0o",
        "0xGG",
        "0x",
        "1__000",
        "123_",
        "0_1",
        "1._2",
        "1e_2",
        "1e+_2",
        "1e+",
        "1e-",
        "12.5n",
        ".5n",
        "1e3n",
        "0123n",
        "123abc",
        "1.2abc"
    })
    void invalidNumbers(String input) {

        LexicalAnalysisResult result = analyzer.analyze(input);

        assertEquals(1, result.errors().size(),
                "Expected one lexical error: " + input);

        assertTrue(result.tokens().isEmpty(),
                "Invalid number produced tokens: " + input);
    }
}
