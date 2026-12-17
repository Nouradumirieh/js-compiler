parser grammar JavaScriptParser;

options { tokenVocab=JavaScriptLexer; }

// Initial parser implementation: statements and control flow, plus the expression
// forms needed by those statements. Semicolons are explicit in this first version;
// automatic semicolon insertion needs line-terminator information from the lexer.

program
    : (statement | comment)* EOF
    ;

statement
    : blockStatement
    | variableStatement
    | functionDeclaration
    | classDeclaration
    | comment
    | ifStatement
    | iterationStatement
    | switchStatement
    | tryStatement
    | breakStatement
    | continueStatement
    | returnStatement
    | throwStatement
    | debuggerStatement
    | emptyStatement
    | expressionStatement
    | labelledStatement
    | withStatement
    ;

withStatement
    : KW_WITH PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement
    ;
    
labelledStatement
    : IDENTIFIER PUNCT_COLON statement
    ;

blockStatement
    : PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

emptyStatement
    : PUNCT_SEMI_COLON
    ;

expressionStatement
    : expression PUNCT_SEMI_COLON
    ;

variableStatement
    : variableDeclarationList PUNCT_SEMI_COLON
    ;

variableDeclarationList
    : (KW_VAR | KW_LET) variableDeclaration (PUNCT_COMMA variableDeclaration)*
    | KW_CONST constVariableDeclaration (PUNCT_COMMA constVariableDeclaration)*
    ;

constVariableDeclaration
    : bindingTarget OP_ASSIGN assignmentExpression
    ;

variableDeclaration
    : bindingTarget (OP_ASSIGN assignmentExpression)?
    ;

bindingTarget
    : bindingIdentifier
    | bindingPattern
    ;

bindingIdentifier
    : IDENTIFIER
    | PRIVATE_IDENTIFIER
    ;

functionDeclaration
    : KW_FUNCTION OP_MULTIPLY? IDENTIFIER formalParameters blockStatement
    ;

formalParameters
    : PUNCT_OPEN_PAREN (formalParameter (PUNCT_COMMA formalParameter)* PUNCT_COMMA?)? PUNCT_CLOSE_PAREN
    ;

formalParameter
    : PUNCT_ELLIPSIS? bindingTarget (OP_ASSIGN assignmentExpression)?
    ;

classDeclaration
    : KW_CLASS IDENTIFIER (KW_EXTENDS assignmentExpression)? classBody
    ;

classBody
    : PUNCT_LBRACE classElement* PUNCT_RBRACE
    ;

classElement
    : KW_STATIC? propertyName formalParameters blockStatement
    | propertyName (OP_ASSIGN assignmentExpression)? PUNCT_SEMI_COLON
    | PUNCT_SEMI_COLON
    ;

propertyName
    : identifierName
    | PRIVATE_IDENTIFIER
    | STRING_SINGLE
    | STRING_DOUBLE
    | numericLiteral
    | computedPropertyName
    ;

ifStatement
    : KW_IF PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement
      (KW_ELSE statement)?
    ;

iterationStatement
    : whileStatement
    | doWhileStatement
    | forStatement
    ;

whileStatement
    : KW_WHILE PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement
    ;

doWhileStatement
    : KW_DO statement KW_WHILE PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN PUNCT_SEMI_COLON
    ;

forStatement
    : KW_FOR PUNCT_OPEN_PAREN
      forInitializer?
      PUNCT_SEMI_COLON
      expression?
      PUNCT_SEMI_COLON
      expression?
      PUNCT_CLOSE_PAREN
      statement

    | KW_FOR PUNCT_OPEN_PAREN
      forBinding
      (KW_IN | KW_OF)
      expression
      PUNCT_CLOSE_PAREN
      statement
    ;

forInitializer
    : (KW_VAR | KW_LET) variableDeclaration (PUNCT_COMMA variableDeclaration)*
    | KW_CONST constVariableDeclaration (PUNCT_COMMA constVariableDeclaration)*
    | expression
    ;

forBinding
    : (KW_VAR | KW_LET | KW_CONST) bindingIdentifier
    | leftHandSideExpression
    ;

switchStatement
    : KW_SWITCH PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN
      PUNCT_LBRACE caseClause* defaultClause? caseClause* PUNCT_RBRACE
    ;

caseClause
    : KW_CASE expression PUNCT_COLON statement*
    ;

defaultClause
    : KW_DEFAULT PUNCT_COLON statement*
    ;

breakStatement
    : KW_BREAK IDENTIFIER? PUNCT_SEMI_COLON
    ;

continueStatement
    : KW_CONTINUE IDENTIFIER? PUNCT_SEMI_COLON
    ;

returnStatement
    : KW_RETURN expression? PUNCT_SEMI_COLON
    ;

throwStatement
    : KW_THROW expression PUNCT_SEMI_COLON
    ;

debuggerStatement
    : KW_DEBUGGER PUNCT_SEMI_COLON
    ;

tryStatement
    : KW_TRY blockStatement catchClause? finallyClause?
    ;

catchClause
    : KW_CATCH (PUNCT_OPEN_PAREN bindingIdentifier PUNCT_CLOSE_PAREN)? blockStatement
    ;

finallyClause
    : KW_FINALLY blockStatement
    ;

comment
    : SINGLE_LINE_COMMENT
    | MULTI_LINE_COMMENT
    ;

stringLiteral
    : STRING_SINGLE
    | STRING_DOUBLE
    ;

// Expressions are split into precedence levels. Assignment and exponentiation
// associate to the right; the other binary levels associate to the left.
expression
    : assignmentExpression (PUNCT_COMMA assignmentExpression)*
    ;

assignmentExpression
    : leftHandSideExpression assignmentOperator assignmentExpression
    | conditionalExpression
    ;

assignmentOperator
    : OP_ASSIGN | OP_PLUS_ASSIGN | OP_MINUS_ASSIGN | OP_MULTIPLY_ASSIGN
    | OP_DIVIDE_ASSIGN | OP_MODULO_ASSIGN | OP_EXPONENT_ASSIGN
    | OP_LEFT_SHIFT_ASSIGN | OP_RIGHT_SHIFT_ASSIGN | OP_UNSIGNED_RIGHT_SHIFT_ASSIGN
    | OP_BITWISE_AND_ASSIGN | OP_BITWISE_OR_ASSIGN | OP_BITWISE_XOR_ASSIGN
    | OP_LOGICAL_AND_ASSIGN | OP_LOGICAL_OR_ASSIGN | OP_NULLISH_ASSIGN
    ;

conditionalExpression
    : nullishExpression (PUNCT_QUESTION assignmentExpression PUNCT_COLON assignmentExpression)?
    ;

nullishExpression
    : logicalOrExpression (OP_NULLISH_COALESCING logicalOrExpression)*
    ;

logicalOrExpression
    : logicalAndExpression (OP_LOGICAL_OR logicalAndExpression)*
    ;

logicalAndExpression
    : bitwiseOrExpression (OP_LOGICAL_AND bitwiseOrExpression)*
    ;

bitwiseOrExpression
    : bitwiseXorExpression (OP_BITWISE_OR bitwiseXorExpression)*
    ;

bitwiseXorExpression
    : bitwiseAndExpression (OP_BITWISE_XOR bitwiseAndExpression)*
    ;

bitwiseAndExpression
    : equalityExpression (OP_BITWISE_AND equalityExpression)*
    ;

equalityExpression
    : relationalExpression ((OP_EQUALS | OP_NOT_EQUALS | OP_STRICT_EQUALS | OP_STRICT_NOT_EQUALS) relationalExpression)*
    ;

relationalExpression
    : shiftExpression ((OP_LESS_THAN | OP_GREATER_THAN | OP_LESS_THAN_OR_EQUAL | OP_GREATER_THAN_OR_EQUAL | KW_IN | KW_INSTANCEOF) shiftExpression)*
    ;

shiftExpression
    : additiveExpression ((OP_LEFT_SHIFT | OP_RIGHT_SHIFT | OP_UNSIGNED_RIGHT_SHIFT) additiveExpression)*
    ;

additiveExpression
    : multiplicativeExpression ((OP_PLUS | OP_MINUS) multiplicativeExpression)*
    ;

multiplicativeExpression
    : exponentExpression ((OP_MULTIPLY | OP_DIVIDE | OP_MODULO) exponentExpression)*
    ;

exponentExpression
    : unaryExpression (OP_EXPONENT exponentExpression)?
    ;

unaryExpression
    : (OP_PLUS | OP_MINUS | OP_LOGICAL_NOT | OP_BITWISE_NOT | KW_TYPEOF | KW_VOID | KW_DELETE) unaryExpression
    | (OP_INCREMENT | OP_DECREMENT) leftHandSideExpression
    | leftHandSideExpression (OP_INCREMENT | OP_DECREMENT)?
    ;

leftHandSideExpression
    : primaryExpression memberSuffix*
    ;

memberSuffix
    : PUNCT_DOT propertyName
    | PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET
    | OP_OPTIONAL_CHAINING propertyName
    | OP_OPTIONAL_CHAINING PUNCT_OPEN_PAREN arguments? PUNCT_CLOSE_PAREN
    | PUNCT_OPEN_PAREN arguments? PUNCT_CLOSE_PAREN
    ;

arguments
    : assignmentExpression (PUNCT_COMMA assignmentExpression)* PUNCT_COMMA?
    ;

primaryExpression
    : IDENTIFIER
    | PRIVATE_IDENTIFIER
    | BOOLEAN
    | KW_NULL
    | numericLiteral
    | STRING_SINGLE | STRING_DOUBLE
    | KW_THIS | KW_SUPER
    | PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN
    | arrayLiteral
    | objectLiteral
    | templateLiteral
    | newExpression
    ;

arrayLiteral
    : PUNCT_OPEN_BRACKET (arrayElement? PUNCT_COMMA)* arrayElement? PUNCT_CLOSE_BRACKET
    ;

// ---- Array Literals - Member 2 ----
arrayElement
    : PUNCT_ELLIPSIS? assignmentExpression
    ;

objectLiteral
    : PUNCT_LBRACE (objectProperty (PUNCT_COMMA objectProperty)* PUNCT_COMMA?)? PUNCT_RBRACE
    ;

templateLiteral
    : TEMPLATE_START templatePart* TEMPLATE_END
    ;

newExpression
    : KW_NEW (IDENTIFIER | KW_SUPER)
      (PUNCT_DOT propertyName
      | PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET)*
      (PUNCT_OPEN_PAREN arguments? PUNCT_CLOSE_PAREN)?
    ;

templatePart
    : TEMPLATE_TEXT
    | TEMPLATE_ESCAPE
    | TEMPLATE_DOLLAR
    | templateSubstitution
    ;

templateSubstitution
    : TEMPLATE_EXPR_START expression PUNCT_RBRACE
    ;

propertyDefinition
    : objectProperty
    ;

// ---- Numeric Literals - Member 2 ----
numericLiteral
    : INTEGER | FLOAT | HEX_NUMBER | OCTAL_NUMBER | BINARY_NUMBER | BIGINT
    | LEGACY_OCTAL | LEGACY_DECIMAL
    ;

objectProperty
    : propertyName PUNCT_COLON assignmentExpression
    | PUNCT_ELLIPSIS assignmentExpression
    | identifierReference
    ;

// ---- Object Literals - Member 2 ----
computedPropertyName
    : PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET
    ;

identifierReference
    : IDENTIFIER
    ;

identifierName
    : IDENTIFIER
    | KW_BREAK | KW_CASE | KW_CATCH | KW_CLASS | KW_CONST | KW_CONTINUE
    | KW_DEBUGGER | KW_DEFAULT | KW_DELETE | KW_DO | KW_ELSE | KW_EXPORT
    | KW_EXTENDS | KW_FINALLY | KW_FOR | KW_FUNCTION | KW_IF | KW_IMPORT
    | KW_IN | KW_INSTANCEOF | KW_NEW | KW_RETURN | KW_SUPER | KW_SWITCH
    | KW_THIS | KW_THROW | KW_TRY | KW_TYPEOF | KW_VAR | KW_VOID | KW_WHILE
    | KW_WITH | KW_ENUM | KW_AWAIT | KW_YIELD | KW_LET | KW_IMPLEMENTS
    | KW_INTERFACE | KW_PACKAGE | KW_PRIVATE | KW_PROTECTED | KW_PUBLIC
    | KW_STATIC | KW_NULL | BOOLEAN
    ;

bindingPattern
    : arrayBindingPattern
    | objectBindingPattern
    ;

// ---- Destructuring - Member 2 ----
bindingElement
    : bindingTarget initializer?
    ;

initializer
    : OP_ASSIGN assignmentExpression
    ;

arrayBindingPattern
    : PUNCT_OPEN_BRACKET (bindingElement? PUNCT_COMMA)* (bindingElement | arrayBindingRestElement)? PUNCT_CLOSE_BRACKET
    ;

// ---- Array Binding Patterns ----
arrayBindingRestElement
    : PUNCT_ELLIPSIS bindingTarget
    ;

objectBindingPattern
    : PUNCT_LBRACE ((bindingProperty PUNCT_COMMA)* (bindingProperty | objectBindingRestProperty)?)? PUNCT_RBRACE
    ;

// ---- Object Binding Patterns ----
bindingProperty
    : propertyName PUNCT_COLON bindingElement
    | bindingIdentifier initializer?
    ;

objectBindingRestProperty
    : PUNCT_ELLIPSIS bindingIdentifier
    ;
