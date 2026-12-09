package edu.compiler.lexer;

import edu.compiler.model.TokenCategory;

/**
 * Decides the report category of a grammar token from its NAME, so nobody has to edit a
 * mapping table when adding a token:
 *
 *   KW_xxx    -> KEYWORD
 *   OP_xxx    -> OPERATOR
 *   PUNCT_xxx -> PUNCTUATION
 *   STRING_xxx   -> STRING            (STRING_SINGLE, STRING_DOUBLE)
 *   TEMPLATE_xxx -> TEMPLATE_LITERAL  (the pieces of a template literal)
 *   a name equal to a TokenCategory constant (INTEGER, IDENTIFIER, ...) -> that category
 * 
 *
 * Rules that never reach the output (skipped whitespace, `more` helpers in modes) still get a
 * token type from ANTLR. They are "internal": the name WS, or a HELPER_ prefix. See isInternal().
 *
 * Any other name is a mistake in the grammar. TokenCategoryCoverageTest checks every token the
 * grammar defines, so the mistake is caught by `mvn test`, not by a user.
 */
public final class TokenCategoryResolver {

    private TokenCategoryResolver() {
    }

    /** True for grammar rules that are consumed inside the lexer and never become output tokens. */
    public static boolean isInternal(String tokenName) {
        return tokenName.equals("WS") || tokenName.startsWith("HELPER_");
    }

    public static TokenCategory resolve(String tokenName) {
        if (tokenName.startsWith("KW_")) {
            return TokenCategory.KEYWORD;
        }
        if (tokenName.startsWith("OP_")) {
            return TokenCategory.OPERATOR;
        }
        if (tokenName.startsWith("PUNCT_")) {
            return TokenCategory.PUNCTUATION;
        }
if (tokenName.equals("LEGACY_OCTAL")) {
            return TokenCategory.OCTAL_NUMBER;
        }
        if (tokenName.equals("LEGACY_DECIMAL")) {
            return TokenCategory.INTEGER;
        }

 if (tokenName.startsWith("STRING_")) {
            return TokenCategory.STRING;
        }
        if (tokenName.startsWith("TEMPLATE_")) {
            return TokenCategory.TEMPLATE_LITERAL;
        }




        try {
            return TokenCategory.valueOf(tokenName);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Grammar token '" + tokenName + "' has no category. "
                    + "Rename it (KW_, OP_, PUNCT_ prefix or a TokenCategory name); see JavaScriptLexer.g4.", e);
        }
    }
}
