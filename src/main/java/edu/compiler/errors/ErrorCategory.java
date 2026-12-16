package edu.compiler.errors;

/**
 * Which phase found the error. The label is what the report prints in front of the position,
 * e.g. "Lexical Error: Line 2, Column 8: ...".
 */
public enum ErrorCategory {
    LEXICAL("Lexical Error"),
    SYNTACTICAL("Syntax Error");

    private final String label;

    ErrorCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
