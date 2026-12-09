package edu.compiler.model;

/**
 * The token types the assignment PDF asks for. This is what gets printed after "Type:".
 *
 * The grammar itself defines finer-grained tokens (KW_IF, OP_PLUS, ...) that the future parser
 * will use; each of them maps to one category here (see edu.compiler.lexer.TokenCategoryResolver).
 *
 * Open point: the PDF lists "Variable" as a category but does not say how it differs from
 * IDENTIFIER, so it is deliberately not here yet.
 */
public enum TokenCategory {
    KEYWORD,
    BOOLEAN,
    INTEGER,
    FLOAT,
    HEX_NUMBER,
    OCTAL_NUMBER,
    BINARY_NUMBER,
    BIGINT,
    STRING,
    TEMPLATE_LITERAL,
    OPERATOR,
    PUNCTUATION,
    IDENTIFIER,
    PRIVATE_IDENTIFIER,
    SINGLE_LINE_COMMENT,
    MULTI_LINE_COMMENT
}
