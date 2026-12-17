package edu.compiler.errors;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.misc.IntervalSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Parser twin of LexicalErrorCollector: turns ANTLR's parser errors into CompilerError objects.
 *
 * ANTLR's own messages are hard to read ("mismatched input ';' expecting {'class', 'delete', ...}"),
 * so this class rewrites them into short sentences:
 *   "Unexpected token; expected an expression"   /   "Missing ';'"   /   "Unexpected token; expected ')'"
 * The offending token is stored separately and printed by the report.
 *
 * The position is the offending token's start (line 1-based, column 0-based), as for the lexer.
 */
public final class SyntaxErrorCollector extends BaseErrorListener {

    /** Above this many possible tokens, listing them would only be noise. */
    private static final int MAX_EXPECTED_TO_LIST = 5;

    private final List<CompilerError> errors = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg, RecognitionException e) {
        String text = "";
        if (offendingSymbol instanceof Token token) {
            text = token.getType() == Token.EOF ? "<EOF>" : token.getText();
        }

        String message;
        if (msg.startsWith("missing ")) {
            // ANTLR inserted a token it expected, e.g. "missing ';' at '}'"
            int at = msg.lastIndexOf(" at ");
            String what = at > 0 ? msg.substring("missing ".length(), at) : msg.substring("missing ".length());
            message = "Missing " + what;
        } else {
            message = "Unexpected token" + expectedHint(recognizer);
        }
        errors.add(new CompilerError(ErrorCategory.SYNTACTICAL, message, line, charPositionInLine, text));
    }

    /** "; expected ')'" when only a few tokens are possible, "; expected an expression" when it is a long list. */
    private static String expectedHint(Recognizer<?, ?> recognizer) {
        if (!(recognizer instanceof Parser parser)) {
            return "";
        }
        try {
            IntervalSet expected = parser.getExpectedTokens();
            Vocabulary vocabulary = parser.getVocabulary();
            Set<String> names = new LinkedHashSet<>();
            for (int type : expected.toList()) {
                names.add(type == Token.EOF ? "end of file" : vocabulary.getDisplayName(type));
            }
            if (names.contains("IDENTIFIER") && names.contains("INTEGER")) {
                return "; expected an expression";
            }
            if (!names.isEmpty() && names.size() <= MAX_EXPECTED_TO_LIST) {
                return "; expected " + String.join(" or ", names);
            }
        } catch (RuntimeException ignored) {
            // no hint is better than a crash inside the error reporter
        }
        return "";
    }

    public List<CompilerError> errors() {
        return Collections.unmodifiableList(errors);
    }
}
