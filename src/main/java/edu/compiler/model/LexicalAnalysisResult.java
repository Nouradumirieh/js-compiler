package edu.compiler.model;

import edu.compiler.errors.LexicalError;

import java.util.List;

/** Everything the lexical analysis produces: the tokens and the lexical errors, in source order. */
public record LexicalAnalysisResult(List<LexToken> tokens, List<LexicalError> errors) {

    public LexicalAnalysisResult {
        tokens = List.copyOf(tokens);
        errors = List.copyOf(errors);
    }
}
