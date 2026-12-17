package edu.compiler.report;

import edu.compiler.errors.CompilerError;
import edu.compiler.model.SyntaxAnalysisResult;

/**
 * Turns a SyntaxAnalysisResult into text. Prints nothing itself (Main prints).
 *
 * Error line:   Syntax Error: Line 3, Column 5: Unexpected token; expected ')' near ';'
 * Last line:    Result: PASSED   or   Result: FAILED (2 errors)
 *
 * Positions are printed exactly as stored (line 1-based, column 0-based, like Phase 1). If the TA
 * wants 1-based columns, change column() in line() below, in this one place.
 */
public final class SyntaxReportFormatter {

    private final boolean showTree;

    public SyntaxReportFormatter(boolean showTree) {
        this.showTree = showTree;
    }

    public String format(SyntaxAnalysisResult result) {
        StringBuilder out = new StringBuilder();
        if (showTree) {
            out.append("Parse tree:\n").append(result.treeText()).append("\n\n");
        }
        for (CompilerError error : result.errors()) {
            out.append(line(error)).append('\n');
        }
        if (result.success()) {
            out.append("Result: PASSED\n");
        } else {
            int n = result.errors().size();
            out.append("Result: FAILED (").append(n).append(n == 1 ? " error)" : " errors)").append('\n');
        }
        return out.toString();
    }

    private static String line(CompilerError error) {
        String near = "<EOF>".equals(error.offendingText())
                ? " near end of file"
                : error.offendingText().isEmpty() ? "" : " near '" + error.offendingText() + "'";
        return error.category().label() + ": Line " + error.line()
                + ", Column " + error.column() + ": " + error.message() + near;
    }
}
