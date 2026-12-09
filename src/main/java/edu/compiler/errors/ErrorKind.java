package edu.compiler.errors;

/**
 * The kinds of lexical error, each with the message printed in the report.
 *
 * The PDF names one message, "Invalid or unexpected token", and uses it for the unterminated
 * string example. Add a new kind only when the team decides a case needs its own message.
 */
public enum ErrorKind {
    INVALID_TOKEN("Invalid or unexpected token");

    private final String message;

    ErrorKind(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
