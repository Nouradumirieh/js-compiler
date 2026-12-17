lexer grammar JavaScriptLexer;


@members {
    private java.util.Deque<Integer> templateBraceDepth = new java.util.ArrayDeque<>();

    // Where each still-open template literal started (line, column), outermost first.
    // Used only to report "unterminated template literal" at the end of the input.
    private java.util.Deque<int[]> templateStarts = new java.util.ArrayDeque<>();

    // Reports a lexical error through the normal ANTLR error channel (LexicalErrorCollector).
    private void reportLexerError(int line, int column, String message) {
        getErrorListenerDispatch().syntaxError(this, null, line, column, message, null);
    }

    // Called once when the input ends: a template literal that was never closed is an error.
    @Override
    public org.antlr.v4.runtime.Token emitEOF() {
        if (!templateStarts.isEmpty()) {
            int[] start = templateStarts.peekLast();
            reportLexerError(start[0], start[1], "unterminated template literal");
            templateStarts.clear();
        }
        return super.emitEOF();
    }
}







// ---- 0. Shared fragments ------------------------------------------------------------


// UNICODE ESCAPE FRAGMENTS

fragment HEX_DIGIT
    : [0-9a-fA-F]
    ;

fragment UNICODE_ESCAPE
    : 'u' HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT
    | 'u' '{' HEX_DIGIT+ '}'
    ;


// ---- 1. Keywords and booleans -------------------------------------------------------

KW_BREAK       : 'break';
KW_CASE        : 'case';
KW_CATCH       : 'catch';
KW_CLASS       : 'class';
KW_CONST       : 'const';
KW_CONTINUE    : 'continue';
KW_DEBUGGER    : 'debugger';
KW_DEFAULT     : 'default';
KW_DELETE      : 'delete';
KW_DO          : 'do';
KW_ELSE        : 'else';
KW_EXPORT      : 'export';
KW_EXTENDS     : 'extends';
KW_FINALLY     : 'finally';
KW_FOR         : 'for';
KW_FUNCTION    : 'function';
KW_IF          : 'if';
KW_IMPORT      : 'import';
KW_IN          : 'in';
KW_INSTANCEOF  : 'instanceof';
KW_NEW         : 'new';
KW_RETURN      : 'return';
KW_SUPER       : 'super';
KW_SWITCH      : 'switch';
KW_THIS        : 'this';
KW_THROW       : 'throw';
KW_TRY         : 'try';
KW_TYPEOF      : 'typeof';
KW_VAR         : 'var';
KW_VOID        : 'void';
KW_WHILE       : 'while';
KW_WITH        : 'with';

// Future reserved word
KW_ENUM        : 'enum';

// Context-dependent reserved words
KW_AWAIT       : 'await';
KW_YIELD       : 'yield';

// Strict-mode-restricted words
KW_LET         : 'let';
KW_IMPLEMENTS  : 'implements';
KW_INTERFACE   : 'interface';
KW_PACKAGE     : 'package';
KW_PRIVATE     : 'private';
KW_PROTECTED   : 'protected';
KW_PUBLIC      : 'public';
KW_STATIC      : 'static';
// Contextual keywords
// These can also be used as identifiers in appropriate contexts.

KW_ASYNC       : 'async';
KW_OF          : 'of';
KW_AS          : 'as';
KW_FROM        : 'from';
KW_GET         : 'get';
KW_SET         : 'set';
KW_META        : 'meta';
KW_TARGET      : 'target';


// BOOLEAN AND NULL LITERALS

BOOLEAN
    : 'true'
    | 'false'
    ;

KW_NULL           // `null` is a reserved word (open question for the TA: its own type?)
    : 'null'
    ;


// ---- 2. Numbers: INTEGER, FLOAT, HEX_NUMBER, OCTAL_NUMBER, BIGINT -------------------

fragment DIGITS
    : [0-9]+ ('_'? [0-9]+)*
    ;

// Valid examples: 0, 123, 1_000
// Invalid full match: 0_1
// Decimal integer without invalid leading zeros
fragment DECIMAL_INTEGER
    : '0'
    | [1-9] ('_'? [0-9])*
    ;

// Examples: e3, E+5, e-2, e2_0
// Exponent used in decimal numbers
fragment EXPONENT
    : [eE] [+-]? DIGITS
    ;

// Examples: FF, A3, AB_CD
// Hexadecimal digits: 0-9, A-F, a-f
fragment HEX_DIGITS
    : [0-9a-fA-F]+ ('_'? [0-9a-fA-F]+)*
    ;

// Examples: 77, 755, 7_5
// Octal digits: 0-7
fragment OCTAL_DIGITS
    : [0-7]+ ('_'? [0-7]+)*
    ;

// Examples: 1010, 10_01, 0_1
// Binary digits: 0 and 1
fragment BINARY_DIGITS
    : [01]+ ('_'? [01]+)*
    ;


// Examples: 123n, 1_000n, 0xFFn, 0o77n, 0b101n
// BigInt supports decimal, hex, octal and binary
BIGINT
    : DECIMAL_INTEGER 'n'
    | '0' [xX] HEX_DIGITS 'n'
    | '0' [oO] OCTAL_DIGITS 'n'
    | '0' [bB] BINARY_DIGITS 'n'
    ;

// Examples: 0xFF, 0XAB, 0xAB_CD
// Hexadecimal number
HEX_NUMBER
    : '0' [xX] HEX_DIGITS
    ;

// Examples: 0o77, 0O755, 0o7_5
// Modern octal number
OCTAL_NUMBER
    : '0' [oO] OCTAL_DIGITS
    ;

// Examples: 0b1010, 0B101, 0b10_01
// Binary number
BINARY_NUMBER
    : '0' [bB] BINARY_DIGITS
    ;

// Examples: 3.14, .5, 5., 1e3, 1.2e+3
// Floating-point and exponential numbers
FLOAT
    : DECIMAL_INTEGER '.' DIGITS? EXPONENT?
    | '.' DIGITS EXPONENT?
    | DECIMAL_INTEGER EXPONENT
    ;

// Examples: 0, 123, 1_000, 10_000
// Decimal integer
INTEGER
    : DECIMAL_INTEGER
    ;


// Examples: 0123, 007, 00
// Legacy octal - accepted by the project; Strict Mode is not enforced.
LEGACY_OCTAL
    : '0' [0-7]+
    ;

// Examples: 08, 089, 0128
// Legacy decimal - accepted by the project; Strict Mode is not enforced.
LEGACY_DECIMAL
    : '0' [0-9]* [89] [0-9]*
    ;

HELPER_INVALID_NUMBER


    // Examples: 0b102, 0b, 0b10abc
    : (
      '0' [bB] [0-9a-zA-Z_]*

    // Examples: 0o89, 0o, 0o78
    | '0' [oO] [0-9a-zA-Z_]*

    // Examples: 0xGG, 0x, 0xFFG
    | '0' [xX] [0-9a-zA-Z_]*


    // Examples: 1__000, 12__34
    | DIGITS '__' [0-9_]*

    // Examples: 123_, 1_000_
    | DIGITS '_'

    // Examples: 0_1, 0_123
    | '0_' [0-9_]*

    // Examples: 1._2, 12._34
    | DIGITS '.' '_' [0-9_]*


    // Examples: 1e_2, 1e+_2, 1e-_3
    | DIGITS [eE] [+-]? '_' [0-9_]*

    // Examples: 1.5e_2, 12.3e+_2
    | DECIMAL_INTEGER '.' DIGITS?
      [eE] [+-]? '_' [0-9_]*

    // Examples: .5e+_2, .5e-_3
    | '.' DIGITS
      [eE] [+-]? '_' [0-9_]*


    // Examples: 12.5n, 1.2e3n
    | DIGITS '.' DIGITS? EXPONENT? 'n'

    // Examples: .5n, .5e2n
    | '.' DIGITS EXPONENT? 'n'

    // Examples: 1e3n, 12e+2n
    | DIGITS EXPONENT 'n'

    // Examples: 0123n, 007n
    | '0' [0-9]+ 'n'

    // Examples: 1e, 1e+, 1e-
    | DIGITS [eE] [+-]?

    // Examples: 1.2e, 1.2e+, 1.2e-
    | DECIMAL_INTEGER '.' DIGITS?
      [eE] [+-]?

    // Examples: .5e, .5e+, .5e-
    | '.' DIGITS [eE] [+-]?


    // Examples: 123abc, 123é, 123متغير
    | DIGITS ID_START_CHAR ID_CONTINUE_CHAR*

    // Examples: 1.2abc, 12.5hello
    | DECIMAL_INTEGER '.' DIGITS
      ID_START_CHAR ID_CONTINUE_CHAR*

    // Examples: .5abc, .25hello
    | '.' DIGITS
      ID_START_CHAR ID_CONTINUE_CHAR*

    // Examples: 1.2e+3abc, 1.5e2hello
    | DECIMAL_INTEGER '.' DIGITS? EXPONENT
      ID_START_CHAR ID_CONTINUE_CHAR*

    // Examples: 1e+3abc, 12e2hello
    | DECIMAL_INTEGER EXPONENT
      ID_START_CHAR ID_CONTINUE_CHAR*

    // Examples: .5e+2abc, .25e3hello
    | '.' DIGITS EXPONENT
      ID_START_CHAR ID_CONTINUE_CHAR*


    // Examples: 0123.5, 007.2, 08.5
    | '0' [0-9]+ '.' DIGITS? EXPONENT?

    // Examples: 0123e2, 08e2
    | '0' [0-9]+ EXPONENT


    // Examples: 1.2_, 1.2__3, 1.2e+3_
    | DECIMAL_INTEGER '.' DIGITS EXPONENT?
      '_' [0-9_]*

    // Examples: .5_, .5__2
    | '.' DIGITS '_' [0-9_]*


    // Examples: .5e+3_, .5e+3__4
    | '.' DIGITS EXPONENT '_' [0-9_]*

    // Examples: 1e+3_, 1e+3__4
    | DECIMAL_INTEGER EXPONENT '_' [0-9_]*
     // Examples: 1.toString(), 0.valueOf(), 12.abc
    | DECIMAL_INTEGER '.' [a-zA-Z$_] [a-zA-Z0-9_$]*

    )
    { reportLexerError(_tokenStartLine, _tokenStartCharPositionInLine, "invalid number"); }
    -> skip
    ;




// ---- 3. Strings and template literals -----------------------------------------------



TEMPLATE_START: '`' { templateStarts.push(new int[] { _tokenStartLine, _tokenStartCharPositionInLine }); } -> pushMode(TEMPLATE);


STRING_SINGLE:
  '\'' (
    '\\' ~[\r\n]
    | '\\' '\r'? '\n'
    | '\\' '\r'
    | ~['\\\r\n]
  )* '\'';

STRING_DOUBLE:
  '"' (
    '\\' ~[\r\n] 
    | '\\' ('\r' '\n'? | '\n')
    | ~["\\\r\n] 
  )* '"';

// ---- 4. Comments --------------------------------------------------------------------


SINGLE_LINE_COMMENT: '//' ~[\r\n]* -> channel(HIDDEN);

MULTI_LINE_COMMENT: '/*' .*? '*/' -> channel(HIDDEN);
// UNTERMINATED multi-line comment: `/*` that never gets its `*/`.
HELPER_UNTERMINATED_COMMENT
    : '/*' ( ~[*] | '*'+ ~[*/] )* '*'* EOF
      { reportLexerError(_tokenStartLine, _tokenStartCharPositionInLine, "unterminated comment"); }
      -> skip
    ;
// TEMPLATE_LITERAL: '`' ~[`]* '`';


// ---- 5. Operators and punctuation ---------------------------------------------------
// (the rest of the operators/punctuation is still to do; the two braces are here because the
// template literal code needs to count them.)
// Names changed: LBRACE -> PUNCT_LBRACE, RBRACE -> PUNCT_RBRACE.
PUNCT_LBRACE:
 '{' {
          if (!templateBraceDepth.isEmpty()) {
              int depth = templateBraceDepth.pop();
              templateBraceDepth.push(depth + 1);
          }
      };
PUNCT_RBRACE:
  '}' {
          if (!templateBraceDepth.isEmpty()) {
              int depth = templateBraceDepth.pop();

              if (depth == 0) {
                  popMode();
              } else {
                  templateBraceDepth.push(depth - 1);
              }
          }
      };



// ---- 5b. Operators and punctuation (teammate's code) --------------------------------

// Longest operators first

OP_UNSIGNED_RIGHT_SHIFT_ASSIGN : '>>>=' ;

OP_EXPONENT_ASSIGN : '**=' ;

OP_LEFT_SHIFT_ASSIGN : '<<=' ;
OP_RIGHT_SHIFT_ASSIGN : '>>=' ;

OP_LOGICAL_AND_ASSIGN : '&&=' ;
OP_LOGICAL_OR_ASSIGN : '||=' ;
OP_NULLISH_ASSIGN : '??=' ;

OP_PLUS_ASSIGN : '+=' ;
OP_MINUS_ASSIGN : '-=' ;
OP_MULTIPLY_ASSIGN : '*=' ;
OP_DIVIDE_ASSIGN : '/=' ;
OP_MODULO_ASSIGN : '%=' ;

OP_BITWISE_AND_ASSIGN : '&=' ;
OP_BITWISE_OR_ASSIGN : '|=' ;
OP_BITWISE_XOR_ASSIGN : '^=' ;

OP_ASSIGN : '=' ;



OP_STRICT_EQUALS : '===' ;
OP_STRICT_NOT_EQUALS : '!==' ;

OP_EQUALS : '==' ;
OP_NOT_EQUALS : '!=' ;

OP_LESS_THAN_OR_EQUAL : '<=' ;
OP_GREATER_THAN_OR_EQUAL : '>=' ;

OP_LESS_THAN : '<' ;
OP_GREATER_THAN : '>' ;



OP_EXPONENT : '**' ;

OP_INCREMENT : '++' ;
OP_DECREMENT : '--' ;

OP_PLUS : '+' ;
OP_MINUS : '-' ;
OP_MULTIPLY : '*' ;
OP_DIVIDE : '/' ;
OP_MODULO : '%' ;



OP_LOGICAL_AND : '&&' ;
OP_LOGICAL_OR : '||' ;
OP_LOGICAL_NOT : '!' ;

OP_NULLISH_COALESCING : '??' ;


// 5. BITWISE OPERATORS

OP_UNSIGNED_RIGHT_SHIFT : '>>>' ;
OP_RIGHT_SHIFT : '>>' ;
OP_LEFT_SHIFT : '<<' ;

OP_BITWISE_AND : '&' ;
OP_BITWISE_OR : '|' ;
OP_BITWISE_XOR : '^' ;
OP_BITWISE_NOT : '~' ;


// 6. OTHER OPERATORS

OP_ARROW : '=>' ;
OP_OPTIONAL_CHAINING : '?.'
{_input.LA(1) < '0' || _input.LA(1) > '9'}? ;


// 7. PUNCTUATION

// Ellipsis and dot
PUNCT_ELLIPSIS : '...' ;
PUNCT_DOT : '.' ;

// Parentheses
PUNCT_OPEN_PAREN : '(' ;
PUNCT_CLOSE_PAREN : ')' ;

// Braces
// NOT ACTIVE here: `{` and `}` are already defined above as PUNCT_LBRACE / PUNCT_RBRACE (the
// template-literal code needs actions on them). Two rules for the same character cannot both work.
// OpenBrace : '{' ;
// CloseBrace : '}' ;

// Brackets
PUNCT_OPEN_BRACKET : '[' ;
PUNCT_CLOSE_BRACKET : ']' ;

// Separators
PUNCT_SEMI_COLON : ';' ;
PUNCT_COMMA : ',' ;
PUNCT_COLON : ':' ;

// Other punctuation
PUNCT_QUESTION : '?' ;
//PUNCT_HASH : '#' ;



// ---- 6. Identifiers (must stay BELOW keywords and booleans) -------------------------


// IDENTIFIER CHARACTER FRAGMENTS

// Valid characters at the beginning of an identifier

fragment ID_START_CHAR
    : [\p{ID_Start}_$]
    | '\\' UNICODE_ESCAPE
    ;

// Valid characters after the first character
fragment ID_CONTINUE_CHAR
    : [\p{ID_Continue}$\u200C\u200D]
    | '\\' UNICODE_ESCAPE
    ;

// PRIVATE IDENTIFIERS

PRIVATE_IDENTIFIER
    : '#' ID_START_CHAR ID_CONTINUE_CHAR*
    ;

// ORDINARY IDENTIFIERS

IDENTIFIER
    : ID_START_CHAR ID_CONTINUE_CHAR*
    ;


// ---- 7. Whitespace ------------------------------------------------------------------
WS : [ \t\r\n]+ -> skip ;


mode TEMPLATE;

TEMPLATE_END: '`' { if (!templateStarts.isEmpty()) templateStarts.pop(); } -> popMode;

TEMPLATE_EXPR_START:'${' { templateBraceDepth.push(0); } -> pushMode(DEFAULT_MODE);

TEMPLATE_ESCAPE: '\\' .;

TEMPLATE_TEXT: ~[`\\$]+;

TEMPLATE_DOLLAR: '$';

