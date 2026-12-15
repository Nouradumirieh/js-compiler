
parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
}

// ---- Numeric Literals - Member 2 ----

numericLiteral
    : INTEGER
    | FLOAT
    | HEX_NUMBER
    | OCTAL_NUMBER
    | BINARY_NUMBER
    | BIGINT
    | LEGACY_OCTAL
    | LEGACY_DECIMAL
    ;
