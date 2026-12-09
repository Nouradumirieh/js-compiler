package edu.compiler.lexer;

import edu.compiler.errors.LexicalErrorCollector;
import edu.compiler.model.LexToken;
import edu.compiler.model.LexicalAnalysisResult;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

/**
 * The main entry point of the lexical phase: source text in, tokens and errors out.
 *
 * It does no file reading and no printing, so it can be tested with plain strings and reused
 * by later phases.
 *
 * Positions follow ANTLR: lines start at 1, columns start at 0. The assignment PDF does not say
 * which base it expects; if the TA wants 1-based columns, change it here, in this one class.
 */
public final class LexicalAnalyzer {

    public LexicalAnalysisResult analyze(String source) {
        LexicalErrorCollector errorCollector = new LexicalErrorCollector();
        JavaScriptLexer lexer = LexerFactory.create(source);
        lexer.addErrorListener(errorCollector);

        List<LexToken> tokens = new ArrayList<>();
        for (Token token : lexer.getAllTokens()) {
            String name = lexer.getVocabulary().getSymbolicName(token.getType());
            tokens.add(new LexToken(
                    token.getText(),
                    name,
                    TokenCategoryResolver.resolve(name),
                    token.getLine(),
                    token.getCharPositionInLine()));
        }
        return new LexicalAnalysisResult(tokens, errorCollector.errors());
    }
}
