parser grammar JavaScriptParser;

options {
	tokenVocab = JavaScriptLexer;
}

stringLiteral: STRING_SINGLE | STRING_DOUBLE;

// Template literals String input = "`Outer ${`Inner`} End`";
templateLiteral: TEMPLATE_START templatePart* TEMPLATE_END;

// Parts of a template literal
templatePart:
	TEMPLATE_TEXT
	| TEMPLATE_ESCAPE
	| TEMPLATE_DOLLAR
	| templateSubstitution;

// JavaScript expression inside a template
templateSubstitution:
	TEMPLATE_EXPR_START expression PUNCT_RBRACE;

// TEMPORARY: For testing Member 3 only. Replace with the team's expression rule later.
expression:
	expression (OP_MULTIPLY | OP_DIVIDE | OP_MODULO) expression
	| expression (OP_PLUS | OP_MINUS) expression
	| IDENTIFIER
	| INTEGER
	| stringLiteral
	| templateLiteral;