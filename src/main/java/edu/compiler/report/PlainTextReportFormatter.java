package edu.compiler.report;

import edu.compiler.errors.LexicalError;
import edu.compiler.model.LexToken;
import edu.compiler.model.LexicalAnalysisResult;

/**
 * Turns a LexicalAnalysisResult into the text format required by the assignment PDF:
 *
 *   --- Tokens Found ---
 *   Text: [lexeme] -> Type: TYPE (line:column)
 *   ...
 *   --- Lexical Errors: N ---
 *   Error at line:column message
 *
 * It depends only on the model and errors packages (never on ANTLR). Another format, such as
 * JSON, would be a second class like this one reading the same result.
 *
 * Open point: in the PDF the placeholder for the position is Arabic text inside an English code
 * block, and its two words can be read in either order. The PDF's own sentence says "line number
 * then column", and that is what is implemented. To swap the order, change position() below.
 */
public final class PlainTextReportFormatter {
    private final boolean showRuleNames;
           public PlainTextReportFormatter() {
                           this(false);
                         }


 public PlainTextReportFormatter(boolean showRuleNames) {
        this.showRuleNames = showRuleNames;
    }



    public String format(LexicalAnalysisResult result) {
        StringBuilder out = new StringBuilder();

          out.append("--- Tokens Found ---\n");
        for (LexToken token : result.tokens()) {
            out.append("Text: [").append(token.lexeme()).append("]")
               .append(" -> Type: ").append(token.category());
            if (showRuleNames) {
                out.append(" | Rule: ").append(token.tokenName());
            }
            out.append(" (").append(position(token.line(), token.column())).append(")\n");
        }

        out.append("--- Lexical Errors: ").append(result.errors().size()).append(" ---\n");
        for (LexicalError error : result.errors()) {
            out.append("Error at ").append(position(error.line(), error.column()))
               .append(' ').append(error.message()).append('\n');
        }
        return out.toString();
    }

    /** The single place that decides how a position is written. */
    private static String position(int line, int column) {
        return line + ":" + column;
    }
}
