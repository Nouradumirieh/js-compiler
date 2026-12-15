package edu.compiler.parser;

/** One parser diagnostic with its source position. */
public record SyntaxError(int line, int column, String message) {
}
