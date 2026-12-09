package edu.compiler.lexer;

import org.antlr.v4.runtime.Vocabulary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * Guards the grammar: every token it defines must have a report category (or be an internal
 * helper). If this fails after you added a rule, rename the token; see the header of
 * JavaScriptLexer.g4.
 */
class TokenCategoryCoverageTest {

    @Test
    void everyGrammarTokenHasACategory() {
        Vocabulary vocabulary = JavaScriptLexer.VOCABULARY;
        for (int type = 1; type <= vocabulary.getMaxTokenType(); type++) {
            String name = vocabulary.getSymbolicName(type);
            if (name == null || TokenCategoryResolver.isInternal(name)) {
                continue;
            }
            assertDoesNotThrow(() -> TokenCategoryResolver.resolve(name), "token " + name);
        }
    }
}
