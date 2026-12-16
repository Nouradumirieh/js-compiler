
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


    // Additional valid numeric edge cases

    @ParameterizedTest
    @CsvSource({
        "0n, BIGINT",
        "0x0n, BIGINT",
        "0b0n, BIGINT",
        "0o0n, BIGINT",
        "1_000.5_0, FLOAT",
        "1e1_0, FLOAT",
        ".1_5, FLOAT",
        "0XFF, HEX_NUMBER",
        "0B101, BINARY_NUMBER",
        "0O77, OCTAL_NUMBER"
    })
    void validNumericEdgeCases(
            String input, String expectedToken) {

        LexicalAnalysisResult result =
                analyzer.analyze(input);

        assertTrue(result.errors().isEmpty(),
                "Unexpected error: " + input);

        assertEquals(1, result.tokens().size(),
                "Unexpected token count: " + input);

        assertEquals(input,
                result.tokens().get(0).lexeme());

        assertEquals(expectedToken,
                result.tokens().get(0).tokenName());
    }

    // Additional invalid numeric edge cases

    @ParameterizedTest
    @ValueSource(strings = {
        "123nabc",
        "123\u00E9",
        "123\u0645\u062A\u063A\u064A\u0631",
        "0xFF$",
        "0b101$",
        "0o77$",
        "1e+3abc",
        ".5e+2abc",
        "0x_FF",
        "0b_101",
        "0o_77",
        "1e2__3",
        "1.2__3",
        "0xFFnabc",
        "123n_"
    })
    void invalidNumericEdgeCases(String input) {

        LexicalAnalysisResult result =
                analyzer.analyze(input);

        assertEquals(1, result.errors().size(),
                "Expected one lexical error: " + input
                + " | Tokens: " + result.tokens()
                + " | Errors: " + result.errors());

        assertTrue(result.tokens().isEmpty(),
                "Invalid number produced tokens: "
                + input + " | Tokens: " + result.tokens());
    }

}
