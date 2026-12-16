package edu.compiler.errors;

/**
 * One error from ANY phase, in one common shape. Plain immutable data.
 *
 * LexicalError (Phase 1) stays exactly as it was so the Phase 1 output cannot change; this record
 * is what the Phase 2 report uses to show lexical and syntax errors side by side.
 *
 * @param category       which phase found it
 * @param message        what is wrong, in plain words
 * @param line           1-based line (same convention as LexToken)
 * @param column         0-based column (same convention as LexToken)
 * @param offendingText  the text at the error position ("<EOF>" at the end of the file)
 */
public record CompilerError(ErrorCategory category, String message, int line, int column,
                            String offendingText) {

    /** Wraps a Phase 1 error. The lexer does not keep the bad text, so the caller passes it. */
    public static CompilerError fromLexical(LexicalError error, String offendingText) {
        return new CompilerError(ErrorCategory.LEXICAL, error.message(),
                error.line(), error.column(), offendingText);
    }
}
