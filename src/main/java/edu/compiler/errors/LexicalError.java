package edu.compiler.errors;

/**
 * One lexical error. Plain immutable data.
 *
 * @param kind    what went wrong
 * @param message the text printed in the report
 * @param line    1-based line where the problem starts
 * @param column  0-based column where the problem starts (same convention as LexToken)
 */
public record LexicalError(ErrorKind kind, String message, int line, int column) {

    public static LexicalError of(ErrorKind kind, int line, int column) {
        return new LexicalError(kind, kind.message(), line, column);
    }
}
