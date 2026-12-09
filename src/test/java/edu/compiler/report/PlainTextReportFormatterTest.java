package edu.compiler.report;

import edu.compiler.errors.ErrorKind;
import edu.compiler.errors.LexicalError;
import edu.compiler.model.LexToken;
import edu.compiler.model.LexicalAnalysisResult;
import edu.compiler.model.TokenCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Locks the exact output format required by the assignment PDF. No ANTLR involved. */
class PlainTextReportFormatterTest {

    private final PlainTextReportFormatter formatter = new PlainTextReportFormatter();

    @Test
    void tokensAndErrorsAreFormattedAsInThePdf() {
        LexicalAnalysisResult result = new LexicalAnalysisResult(
                List.of(new LexToken("abc", "IDENTIFIER", TokenCategory.IDENTIFIER, 1, 0)),
                List.of(LexicalError.of(ErrorKind.INVALID_TOKEN, 2, 4)));

        assertEquals(
                "--- Tokens Found ---\n"
                        + "Text: [abc] -> Type: IDENTIFIER (1:0)\n"
                        + "--- Lexical Errors: 1 ---\n"
                        + "Error at 2:4 Invalid or unexpected token\n",
                formatter.format(result));
    }

    @Test
    void zeroErrorsStillPrintsTheHeader() {
        LexicalAnalysisResult result = new LexicalAnalysisResult(List.of(), List.of());

        assertEquals(
                "--- Tokens Found ---\n"
                        + "--- Lexical Errors: 0 ---\n",
                formatter.format(result));
    }
}
