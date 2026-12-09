package edu.compiler.lexer;

import edu.compiler.model.TokenCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenCategoryResolverTest {

    @Test
    void prefixesMapToCategories() {
        assertEquals(TokenCategory.KEYWORD, TokenCategoryResolver.resolve("KW_IF"));
        assertEquals(TokenCategory.OPERATOR, TokenCategoryResolver.resolve("OP_PLUS"));
        assertEquals(TokenCategory.PUNCTUATION, TokenCategoryResolver.resolve("PUNCT_LPAREN"));
    }

    @Test
    void categoryNamesMapToThemselves() {
        assertEquals(TokenCategory.IDENTIFIER, TokenCategoryResolver.resolve("IDENTIFIER"));
        assertEquals(TokenCategory.HEX_NUMBER, TokenCategoryResolver.resolve("HEX_NUMBER"));
    }

    @Test
    void unknownNameIsAnError() {
        assertThrows(IllegalStateException.class, () -> TokenCategoryResolver.resolve("Identifier"));
    }

    @Test
    void internalRulesAreRecognised() {
        assertTrue(TokenCategoryResolver.isInternal("WS"));
        assertTrue(TokenCategoryResolver.isInternal("HELPER_STRING_CHAR"));
        assertFalse(TokenCategoryResolver.isInternal("IDENTIFIER"));
    }
}
