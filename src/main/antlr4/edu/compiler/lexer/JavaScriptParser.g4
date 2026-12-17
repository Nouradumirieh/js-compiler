parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
}

// ======================================================
// 1. PROGRAM AND STATEMENTS
// ======================================================

program
    : statement* EOF
    ;

statement
    : blockStatement
    | variableStatement
    | functionDeclaration
    | asyncFunctionDeclaration
    | classDeclaration
    | returnStatement
    | ifStatement
    | iterationStatement
    | switchStatement
    | tryStatement
    | breakStatement
    | continueStatement
    | throwStatement
    | debuggerStatement
    | emptyStatement
    | expressionStatement
    | labelledStatement
    | withStatement
    ;

blockStatement : PUNCT_LBRACE statement* PUNCT_RBRACE;
emptyStatement : PUNCT_SEMI_COLON;
withStatement : KW_WITH PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement;
labelledStatement : IDENTIFIER PUNCT_COLON statement;
ifStatement : KW_IF PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement (KW_ELSE statement)?;
iterationStatement : whileStatement | doWhileStatement | forStatement;
whileStatement : KW_WHILE PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN statement;
doWhileStatement : KW_DO statement KW_WHILE PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN PUNCT_SEMI_COLON;
forStatement
    : KW_FOR PUNCT_OPEN_PAREN forInitializer? PUNCT_SEMI_COLON expression? PUNCT_SEMI_COLON expression? PUNCT_CLOSE_PAREN statement
    | KW_FOR PUNCT_OPEN_PAREN forBinding (KW_IN | KW_OF) expression PUNCT_CLOSE_PAREN statement
    ;
forInitializer : (KW_VAR | KW_LET | KW_CONST) variableDeclarator (PUNCT_COMMA variableDeclarator)* | expression;
forBinding : (KW_VAR | KW_LET | KW_CONST) bindingTarget | expression;
switchStatement : KW_SWITCH PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN PUNCT_LBRACE caseClause* defaultClause? caseClause* PUNCT_RBRACE;
caseClause : KW_CASE expression PUNCT_COLON statement*;
defaultClause : KW_DEFAULT PUNCT_COLON statement*;
breakStatement : KW_BREAK IDENTIFIER? PUNCT_SEMI_COLON;
continueStatement : KW_CONTINUE IDENTIFIER? PUNCT_SEMI_COLON;
throwStatement : KW_THROW expression PUNCT_SEMI_COLON;
debuggerStatement : KW_DEBUGGER PUNCT_SEMI_COLON;
tryStatement : KW_TRY blockStatement catchClause? finallyClause?;
catchClause : KW_CATCH (PUNCT_OPEN_PAREN bindingIdentifier PUNCT_CLOSE_PAREN)? blockStatement;
finallyClause : KW_FINALLY blockStatement;


// ======================================================
// 2. VARIABLE DECLARATIONS
// ======================================================

variableStatement
    : variableDeclaration PUNCT_SEMI_COLON
    ;

variableDeclaration
    : (KW_VAR | KW_LET) variableDeclarator
      (PUNCT_COMMA variableDeclarator)*
    | KW_CONST constDeclarator
      (PUNCT_COMMA constDeclarator)*
    ;

variableDeclarator
    // [Member 5 integration] was: bindingPattern (...). Member 2's bindingPattern only covers [..] and {..};
    // bindingTarget = plain name OR pattern.
    : bindingTarget (OP_ASSIGN expression)?;

constDeclarator
    // [Member 5 integration] was: bindingPattern OP_ASSIGN expression
    : bindingTarget OP_ASSIGN expression;

// [commented out: Member 2's destructuring bindingPattern replaces this placeholder]
// // TODO (Member 2): Extend this rule to support array and object
// // destructuring patterns. Replace this placeholder when Member 2's
// // binding-pattern rules are ready.
// bindingPattern : bindingIdentifier;


// ======================================================
// 3. IDENTIFIERS
// ======================================================

// Current subset: non-strict classic script, outside async/generator contexts.
bindingIdentifier
    : nonStrictClassicIdentifier
    ;

// A name used as a reference. Kept separate from bindingIdentifier
// because ECMAScript applies some different early-error restrictions.
identifierReference
    : nonStrictClassicIdentifier
    ;

nonStrictClassicIdentifier
    : IDENTIFIER
    | strictModeRestrictedWords
    | contextDependentWords
    | contextualWords
    ;


// ======================================================
// 4. KEYWORD CATEGORIES
// ======================================================

alwaysReservedKeywords
    : KW_BREAK | KW_CASE | KW_CATCH | KW_CLASS
    | KW_CONST | KW_CONTINUE | KW_DEBUGGER | KW_DEFAULT
    | KW_DELETE | KW_DO | KW_ELSE | KW_EXPORT
    | KW_EXTENDS | KW_FINALLY | KW_FOR | KW_FUNCTION
    | KW_IF | KW_IMPORT | KW_IN | KW_INSTANCEOF
    | KW_NEW | KW_RETURN | KW_SUPER | KW_SWITCH
    | KW_THIS | KW_THROW | KW_TRY | KW_TYPEOF
    | KW_VAR | KW_VOID | KW_WHILE | KW_WITH
    ;

futureReservedWords
    : KW_ENUM
    ;

strictModeRestrictedWords
    : KW_LET
    | KW_IMPLEMENTS
    | KW_INTERFACE
    | KW_PACKAGE
    | KW_PRIVATE
    | KW_PROTECTED
    | KW_PUBLIC
    | KW_STATIC
    ;

contextDependentWords
    : KW_AWAIT
    | KW_YIELD
    ;

contextualWords
    : KW_ASYNC
    | KW_GET
    | KW_SET
    ;

// The shared lexer does not define separate tokens for contextual words
// such as async, of, get and set. They are emitted as IDENTIFIER.
keywordToken
    : alwaysReservedKeywords
    | futureReservedWords
    | strictModeRestrictedWords
    | contextDependentWords
    | contextualWords
    ;


// ======================================================
// 5. IDENTIFIER NAMES AND PRIVATE IDENTIFIERS
// ======================================================

// IdentifierName is broader than an ordinary binding name:
// reserved words and literal tokens can be property names.
identifierName
    : IDENTIFIER
    | keywordToken
    | BOOLEAN
    | KW_NULL
    ;

privateIdentifierName
    : PRIVATE_IDENTIFIER
    ;


// ======================================================
// 6. BOOLEAN LITERALS
// ======================================================

booleanLiteral
    : BOOLEAN
    ;


// ======================================================
// 7. EXPRESSIONS (CURRENT SUBSET)
// Member 5 owns the full expression/precedence grammar.
// ======================================================


// TODO (Member 5): Replace/extend this basic expression
// structure with Member 5's expression grammar, including
// function calls, member access, indexing, and operator precedence.

// TODO (Member 5): Integrate AwaitExpression into the shared
// expression grammar so await can be used inside async functions.
// Its validity depends on the surrounding async/function/module context.

// TODO (Member 5): Integrate YieldExpression into the shared
// expression grammar.
// It must support:
//   yield
//   yield expression
//   yield* expression
// Coordinate with Member 1 to ensure yield is handled correctly
// inside generator functions and remains usable as an identifier
// in contexts where JavaScript permits it.

// [replaced by Member 5: old expression/memberExpression kept below as comment]
// expression
//     : memberExpression
//     ;
//
// memberExpression
//     : primaryExpression
//       (PUNCT_DOT (identifierName | privateIdentifierName))*
//     ;

// ======================================================================
// 7. EXPRESSIONS  -- Member 5
// ONE directly left-recursive rule. Alternatives are ordered from the
// STRONGEST (top) to the WEAKEST (bottom): ANTLR gives the first alternative
// the highest precedence. <assoc=right> makes an operator right-associative.
// The labels (# Name) let the tree check in Java recognise each form.
// NOTE: no comma operator: the Phase 2 table has none, and teammates use
// `expression` for initializers/arguments where the comma is a separator.
// ======================================================================
expression
    // ---- level 1: member access, indexing, calls, optional chaining (left)
    : expression PUNCT_DOT (identifierName | privateIdentifierName)               # MemberDotExpr
    | expression PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET                # IndexExpr
    | expression arguments                                                        # CallExpr
    | expression OP_OPTIONAL_CHAINING
        ( identifierName
        | PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET
        | arguments )                                                             # OptionalChainExpr
    // ---- level 2: postfix i++ i--
    | expression (OP_INCREMENT | OP_DECREMENT)                                    # PostfixExpr
    // ---- level 3: prefix/unary (right)
    | (OP_INCREMENT | OP_DECREMENT) expression                                    # PrefixExpr
    | (OP_LOGICAL_NOT | OP_MINUS | OP_PLUS | OP_BITWISE_NOT
       | KW_TYPEOF | KW_VOID | KW_DELETE) expression                              # UnaryExpr
    | KW_AWAIT expression                                                         # AwaitExpr
    // ---- level 4: ** (right)
    | <assoc=right> expression OP_EXPONENT expression                             # PowerExpr
    // ---- level 5: * / %
    | expression (OP_MULTIPLY | OP_DIVIDE | OP_MODULO) expression                 # MulDivModExpr
    // ---- level 6: + -
    | expression (OP_PLUS | OP_MINUS) expression                                  # AddSubExpr
    // ---- (not in the table, JS puts them here) shifts
    | expression (OP_LEFT_SHIFT | OP_RIGHT_SHIFT | OP_UNSIGNED_RIGHT_SHIFT) expression  # ShiftExpr
    // ---- level 7: relational
    | expression (OP_LESS_THAN | OP_GREATER_THAN | OP_LESS_THAN_OR_EQUAL
                  | OP_GREATER_THAN_OR_EQUAL | KW_INSTANCEOF | KW_IN) expression  # RelationalExpr
    // ---- level 8: equality
    | expression (OP_EQUALS | OP_NOT_EQUALS | OP_STRICT_EQUALS | OP_STRICT_NOT_EQUALS) expression  # EqualityExpr
    // ---- bitwise (between equality and &&)
    | expression OP_BITWISE_AND expression                                        # BitAndExpr
    | expression OP_BITWISE_XOR expression                                        # BitXorExpr
    | expression OP_BITWISE_OR expression                                         # BitOrExpr
    // ---- level 9: &&      level 10: ||      ??
    | expression OP_LOGICAL_AND expression                                        # LogicalAndExpr
    | expression OP_LOGICAL_OR expression                                         # LogicalOrExpr
    | expression OP_NULLISH_COALESCING expression                                 # NullishExpr
    // ---- level 11: ternary (right)
    | <assoc=right> expression PUNCT_QUESTION expression PUNCT_COLON expression   # TernaryExpr
    // ---- yield and arrow functions (higher than assignment in JS)
    | KW_YIELD (OP_MULTIPLY expression | expression)?                             # YieldExpr
    | arrowFunction                                                               # ArrowExpr
    // ---- level 12: assignment (right)
    | <assoc=right> expression assignmentOperator expression                      # AssignExpr
    // ---- operands (no left recursion)
    | newExpression                                                               # NewExpr
    | KW_SUPER arguments                                                          # SuperCallExpr
    | KW_SUPER PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET                  # SuperIndexExpr
    | PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN                               # ParenExpr
    | primaryExpression                                                           # PrimaryExpr
    ;

assignmentOperator
    : OP_ASSIGN | OP_PLUS_ASSIGN | OP_MINUS_ASSIGN | OP_MULTIPLY_ASSIGN
    | OP_DIVIDE_ASSIGN | OP_MODULO_ASSIGN | OP_EXPONENT_ASSIGN
    | OP_LEFT_SHIFT_ASSIGN | OP_RIGHT_SHIFT_ASSIGN | OP_UNSIGNED_RIGHT_SHIFT_ASSIGN
    | OP_BITWISE_AND_ASSIGN | OP_BITWISE_OR_ASSIGN | OP_BITWISE_XOR_ASSIGN
    | OP_LOGICAL_AND_ASSIGN | OP_LOGICAL_OR_ASSIGN | OP_NULLISH_ASSIGN
    ;

// new Foo   new Foo(1)   new a.b.C(1)   new (expr)(1)
newExpression
    : KW_NEW newCallee arguments?
    ;

newCallee
    : ( primaryExpression | PUNCT_OPEN_PAREN expression PUNCT_CLOSE_PAREN )
      ( PUNCT_DOT (identifierName | privateIdentifierName)
      | PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET )*
    ;

arguments
    : PUNCT_OPEN_PAREN argumentList? PUNCT_CLOSE_PAREN
    ;

argumentList
    : argument (PUNCT_COMMA argument)* PUNCT_COMMA?
    ;

argument
    : PUNCT_ELLIPSIS? expression
    ;

primaryExpression
    : booleanLiteral
    | KW_NULL
    | identifierReference
    | KW_THIS
    | objectLiteral
    | arrayLiteral
    | numericLiteral
    | stringLiteral
    | templateLiteral
    | functionExpression
    | asyncFunctionExpression
    | superProperty
    | classExpression
    ;

// (numericLiteral: Member 1 and Member 2 wrote the identical rule; kept once, here)
numericLiteral
    : INTEGER
    | FLOAT
    | HEX_NUMBER
    | OCTAL_NUMBER
    | BINARY_NUMBER
    | BIGINT
    | LEGACY_OCTAL
    | LEGACY_DECIMAL
    ;

stringLiteral
    : STRING_SINGLE
    | STRING_DOUBLE
    ;

// ---- Template literals - Member 3 ----
templateLiteral
    : TEMPLATE_START templatePart* TEMPLATE_END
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


// ======================================================
// 8. OBJECT LITERALS
// ======================================================

// [commented out: Member 2's objectLiteral is used (section 12)]
// objectLiteral
//     : PUNCT_LBRACE
//       (propertyAssignment
//        (PUNCT_COMMA propertyAssignment)*
//        PUNCT_COMMA?)?
//       PUNCT_RBRACE
//     ;

// [commented out: Member 2's objectProperty replaces propertyAssignment]
// propertyAssignment
//     : propertyName PUNCT_COLON expression
//     ;

// [commented out: Member 2's propertyName is used (section 12)]
// propertyName
//     : identifierName
//     | numericLiteral
//     | stringLiteral
//     ;

classPropertyName
    : privateIdentifierName
    | propertyName
    | computedPropertyName
    ;

// TODO (Member 5): Integrate the completed AssignmentExpression
// grammar here so computed names support the full JavaScript
// expression syntax and correct operator precedence.
// [commented out: Member 2's computedPropertyName is used (section 12)]
// computedPropertyName
//     : PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET
//     ;


// ======================================================
// 9. FUNCTION DECLARATIONS (BASIC VERSION)
// ======================================================

// Optional '*' gives basic generator declaration syntax: function* name() {}
functionDeclaration
    : KW_FUNCTION OP_MULTIPLY? bindingIdentifier
      PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

functionExpression
    : KW_FUNCTION OP_MULTIPLY? bindingIdentifier?
      PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

// TODO (Member 4): Integrate the shared block/statement grammar
// into the function body when Member 4's work is ready.
asyncFunctionDeclaration
    : KW_ASYNC KW_FUNCTION OP_MULTIPLY? bindingIdentifier
      PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

// TODO (Member 4): Integrate the shared block/statement grammar
// into this function body.
asyncFunctionExpression
    : KW_ASYNC KW_FUNCTION OP_MULTIPLY? bindingIdentifier?
      PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;


// TODO (Member 1 + Member 5): Integrate arrowFunction into the
// shared expression grammar.
// Member 1 provides the arrow-function syntax (parameters, =>, and body).
// Member 5 must connect it to the correct expression/assignment grammar
// so arrow functions work in variable initializers, function arguments,
// return expressions, and other valid expression contexts.
// Do not simply add arrowFunction to primaryExpression without
// checking operator precedence and grammar conflicts.

// const getData = async () => 10; this must work when adding the arrow function to the expressions


// const calculate = x => x + 5;
// The arrow function body is itself an expression.
// When Member 5 implements operator precedence, the parser needs to recognize where the arrow function starts and where its body ends.


// TODO (Member 1 + Member 5):
// Integrate arrowFunction as an AssignmentExpression alternative.
// Ensure normal and async arrow functions are recognized in all
// valid expression contexts without breaking operator precedence.

arrowFunction
    : asyncArrowFunction
    | arrowFunctionParameters OP_ARROW arrowFunctionBody
    ;

asyncArrowFunction
    : KW_ASYNC arrowFunctionParameters OP_ARROW arrowFunctionBody
    ;

arrowFunctionParameters
    : bindingIdentifier
    | PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
    ;

arrowFunctionBody
    : expression
    | PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

parameterList
    : parameter (PUNCT_COMMA parameter)* (PUNCT_COMMA restParameter)?
    | restParameter
    ;

parameter
    : bindingIdentifier (OP_ASSIGN expression)?
    ;

restParameter
    : PUNCT_ELLIPSIS bindingIdentifier
    ;


// ======================================================
// 10. CLASSES AND FIELDS (BASIC VERSION)
// ======================================================


// TODO (Member 4): Integrate the shared block/statement grammar
// into method bodies when Member 4's rules are ready.

// TODO (Member 2): Integrate destructuring binding patterns
// into class method parameters.

// TODO (Part 3 - Class Early-Error Validation):
// After parsing a class, validate the following restrictions:
// 1. Reject duplicate constructor methods.
// 2. Reject invalid constructor methods (such as async or generator constructors).
// 3. Reject instance fields named "constructor".
// 4. Reject static methods named "prototype".
// 5. Reject static fields named "prototype" or "constructor".
// 6. Check duplicate private identifiers.
//
// These checks require examining the class members and should
// be implemented in the Part 3 validator.

classDeclaration
    : KW_CLASS bindingIdentifier
      (KW_EXTENDS classHeritage)?
      PUNCT_LBRACE classElement* PUNCT_RBRACE
    ;


// TODO (Member 5): Integrate the completed expression grammar
// into classHeritage so superclass expressions are handled correctly.

// TODO (Part 3 - Validation):
// Check class-expression name scope and other class early errors.
classExpression
    : KW_CLASS bindingIdentifier?
      (KW_EXTENDS classHeritage)?
      PUNCT_LBRACE classElement* PUNCT_RBRACE
    ;

classHeritage
    : expression
    ;

// TODO (Member 5): Extend classHeritage using the completed
// expression grammar so superclass calls such as mixin(Base) work.

classElement
    : classMethod
    | classField
    ;


// TODO (Member 2): Extend setter parameters to support
// destructuring when Member 2's binding-pattern grammar is ready.

// TODO (Member 4): Integrate the shared block/statement grammar
// into getter, setter, and ordinary method bodies.

// TODO (Member 3 / Part 3): Validate accessor-specific restrictions,
// including duplicate getters/setters and their parameter requirements.

// TODO (Member 3 / Part 3):
// Validate private member restrictions:
// - Duplicate private names.
// - Private name access outside its declaring class.
// - Invalid private member declarations.
// - Other private-name early errors.

classMethod
    : KW_STATIC? (
        getterMethod
        | setterMethod
        | ordinaryClassMethod
      )
    ;

getterMethod
    : KW_GET classPropertyName
      PUNCT_OPEN_PAREN PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

setterMethod
    : KW_SET classPropertyName
      PUNCT_OPEN_PAREN parameter PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

ordinaryClassMethod
    : KW_ASYNC? OP_MULTIPLY? classPropertyName
      PUNCT_OPEN_PAREN parameterList? PUNCT_CLOSE_PAREN
      PUNCT_LBRACE statement* PUNCT_RBRACE
    ;

classField
    : KW_STATIC? classPropertyName
      (OP_ASSIGN expression)?
      PUNCT_SEMI_COLON
    ;

// TODO (Part 3 - Context/Early-Error Validation):
// Validate the legal contexts for super:
// 1. super.property is allowed in valid class/object methods
//    and supported class field initializers.
// 2. super.property must be rejected outside valid contexts.
// 3. super() is only allowed in derived class constructors.
// 4. Arrow functions inherit the surrounding super context,
//    but ordinary nested functions do not.

superProperty
    : KW_SUPER PUNCT_DOT identifierName
    ;

// TODO (Member 5): Integrate super() as a call expression,
// and support computed super properties such as super[key].


// ======================================================
// 11. OTHER STATEMENTS
// ======================================================

returnStatement
    : KW_RETURN expression? PUNCT_SEMI_COLON
    ;

expressionStatement
    : expression PUNCT_SEMI_COLON
    ;


// ======================================================
// 12. ARRAYS, OBJECTS, DESTRUCTURING  -- Member 2 (unchanged)
// ======================================================

// ---- Array Literals - Member 2 ----

arrayLiteral
    : PUNCT_OPEN_BRACKET
      (arrayElement? PUNCT_COMMA)* arrayElement?
      PUNCT_CLOSE_BRACKET
    ;

arrayElement
    : PUNCT_ELLIPSIS? expression
    ;


// ---- Object Literals - Member 2 ----

objectLiteral
    : PUNCT_LBRACE
      (objectProperty (PUNCT_COMMA objectProperty)* PUNCT_COMMA?)?
      PUNCT_RBRACE
    ;

objectProperty
    : propertyName PUNCT_COLON expression
    | PUNCT_ELLIPSIS expression
    | identifierReference
    ;

propertyName
    : identifierName
    | STRING_SINGLE
    | STRING_DOUBLE
    | numericLiteral
    | computedPropertyName
    ;

computedPropertyName
    : PUNCT_OPEN_BRACKET expression PUNCT_CLOSE_BRACKET
    ;

// ---- Destructuring - Member 2 ----

bindingPattern
    : arrayBindingPattern
    | objectBindingPattern
    ;

bindingElement
    : bindingTarget initializer?
    ;

bindingTarget
    : bindingIdentifier
    | bindingPattern
    ;

initializer
    : OP_ASSIGN expression
    ;

// ---- Array Binding Patterns ----

arrayBindingPattern
    : PUNCT_OPEN_BRACKET
      (bindingElement? PUNCT_COMMA)*
      (bindingElement | arrayBindingRestElement)?
      PUNCT_CLOSE_BRACKET
    ;

arrayBindingRestElement
    : PUNCT_ELLIPSIS bindingTarget
    ;

// ---- Object Binding Patterns ----

objectBindingPattern
    : PUNCT_LBRACE
      (
          (bindingProperty PUNCT_COMMA)*
          (bindingProperty
           | objectBindingRestProperty)?
      )
      PUNCT_RBRACE
    ;

bindingProperty
    : propertyName PUNCT_COLON bindingElement
    | bindingIdentifier initializer?
    ;

objectBindingRestProperty
    : PUNCT_ELLIPSIS bindingIdentifier
    ;