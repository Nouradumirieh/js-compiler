package edu.compiler.lexer;

import edu.compiler.errors.ErrorKind;
import edu.compiler.errors.LexicalError;
import edu.compiler.model.LexToken;
import edu.compiler.model.LexicalAnalysisResult;
import edu.compiler.model.TokenCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LexicalAnalyzerTest {

    private final LexicalAnalyzer analyzer = new LexicalAnalyzer();

    @Test
    void twoIdentifiersSeparatedBySpace() {
        LexicalAnalysisResult result = analyzer.analyze("abc def");

        assertEquals(2, result.tokens().size());
        assertEquals(new LexToken("abc", "IDENTIFIER", TokenCategory.IDENTIFIER, 1, 0), result.tokens().get(0));
        assertEquals(new LexToken("def", "IDENTIFIER", TokenCategory.IDENTIFIER, 1, 4), result.tokens().get(1));
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void positionsFollowLinesAndColumns() {
        LexicalAnalysisResult result = analyzer.analyze("a\n  b");

        assertEquals(2, result.tokens().get(1).line());
        assertEquals(2, result.tokens().get(1).column());
    }

    @Test
    void emptyInputGivesNothing() {
        LexicalAnalysisResult result = analyzer.analyze("");

        assertTrue(result.tokens().isEmpty());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void unknownCharacterIsReportedAndLexingContinues() {
        LexicalAnalysisResult result = analyzer.analyze("abc @ def");

        assertEquals(2, result.tokens().size());
        assertEquals(1, result.errors().size());
        assertEquals(LexicalError.of(ErrorKind.INVALID_TOKEN, 1, 4), result.errors().get(0));
    }
}
