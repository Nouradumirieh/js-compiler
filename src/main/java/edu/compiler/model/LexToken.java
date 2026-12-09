package edu.compiler.model;

/**
 * One token found in the source. Plain immutable data: it knows nothing about ANTLR.
 *
 * @param lexeme    the exact source text of the token
 * @param tokenName the fine-grained name from the grammar (e.g. KW_IF); used by later phases
 * @param category  the coarse type printed in the report
 * @param line      1-based line where the token starts
 * @param column    0-based column where the token starts (ANTLR's convention; see LexicalAnalyzer)
 */
public record LexToken(String lexeme, String tokenName, TokenCategory category, int line, int column) {
}
