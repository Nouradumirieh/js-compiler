
parser grammar JavaScriptParser;

options {
    tokenVocab = JavaScriptLexer;
}

// ---- Numeric Literals - Member 2 ----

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


// ---- TEMPORARY: Local testing only ----
// Replace with Member 5's expression grammar
// and Member 1's identifier grammar
// before team integration.

expression
    : numericLiteral
    | STRING_SINGLE
    | STRING_DOUBLE
    | BOOLEAN
    | KW_NULL
    | IDENTIFIER
    | arrayLiteral
    | objectLiteral
    ;

identifierReference
    : IDENTIFIER
    ;

identifierName
    : IDENTIFIER
    | KW_BREAK
    | KW_CASE
    | KW_CATCH
    | KW_CLASS
    | KW_CONST
    | KW_CONTINUE
    | KW_DEBUGGER
    | KW_DEFAULT
    | KW_DELETE
    | KW_DO
    | KW_ELSE
    | KW_EXPORT
    | KW_EXTENDS
    | KW_FINALLY
    | KW_FOR
    | KW_FUNCTION
    | KW_IF
    | KW_IMPORT
    | KW_IN
    | KW_INSTANCEOF
    | KW_NEW
    | KW_RETURN
    | KW_SUPER
    | KW_SWITCH
    | KW_THIS
    | KW_THROW
    | KW_TRY
    | KW_TYPEOF
    | KW_VAR
    | KW_VOID
    | KW_WHILE
    | KW_WITH
    | KW_ENUM
    | KW_AWAIT
    | KW_YIELD
    | KW_LET
    | KW_IMPLEMENTS
    | KW_INTERFACE
    | KW_PACKAGE
    | KW_PRIVATE
    | KW_PROTECTED
    | KW_PUBLIC
    | KW_STATIC
    | KW_NULL
    | BOOLEAN
    ;
// TEMPORARY - Member 1 owns this rule.

bindingIdentifier
    : IDENTIFIER
    ;
