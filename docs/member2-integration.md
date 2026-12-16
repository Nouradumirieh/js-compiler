# Member 2 — Integration Contract

## 1. Scope

Member 2 is responsible for:

- Numeric literals and numeric lexical validation.
- Array literals.
- Object literals.
- Array destructuring binding patterns.
- Object destructuring binding patterns.

## 2. Development Branch

`feature/numbers-arrays-objects`

## 3. Public Parser Rules

The following rules are available for integration:

```antlr
numericLiteral
arrayLiteral
objectLiteral
propertyName
computedPropertyName
bindingPattern
bindingTarget
bindingElement
initializer
arrayBindingPattern
objectBindingPattern
```

## 4. Internal Helper Rules

```antlr
arrayElement
objectProperty
arrayBindingRestElement
bindingProperty
objectBindingRestProperty
```

## 5. Temporary Dependencies

The following rules were implemented temporarily to enable independent development and testing:

```antlr
expression
identifierName
identifierReference
bindingIdentifier
```

These temporary definitions must be replaced with the corresponding final rules during integration.

## 6. Integration with Member 1

Member 1 should integrate `bindingPattern` into variable declarations and supported function parameter rules.

The ownership and naming of the following shared rules must be coordinated to avoid duplicate definitions:

- bindingTarget
- bindingElement
- bindingIdentifier
- initializer

Example integration cases:

```javascript
let [a, b] = arr;
const {name, age} = person;
var [first, ...rest] = values;
function test([a, b], {name}) {}
```

## 7. Integration with Member 5

The final expression grammar should support:

```antlr
numericLiteral
arrayLiteral
objectLiteral
```

Array elements, object property values, computed property names, spread elements and binding initializers depend on the expression grammar.

Expressions used in comma-separated lists must not consume separator commas as comma operators.

Expression precedence and associativity remain the responsibility of Member 5.

## 8. Numeric Literal Policy

The team agreed not to enforce Strict Mode in the current phase.

Legacy numeric literals are accepted while preserving their separate token classifications:

- LEGACY_OCTAL
- LEGACY_DECIMAL

Invalid numeric literals are still rejected.

Full ECMAScript Sloppy Mode compatibility has not been established.

## 9. Lexer Improvements

Additional numeric edge-case tests identified four lexical validation failures involving Unicode identifier suffixes and exponent suffixes.

The numeric error rules were updated to handle these cases using the existing identifier fragments:

```antlr
ID_START_CHAR
ID_CONTINUE_CHAR
```

## 10. Testing Results

| Test Suite | Passed |
|---|---:|
| Original Project Tests | 11 |
| Numeric Lexer Tests | 67 |
| Numeric Parser Tests | 34 |
| Array Parser Tests | 57 |
| Object Parser Tests | 74 |
| Destructuring Parser Tests | 100 |
| Total | 343 |

Failures: 0

Errors: 0

Skipped: 0

Build status: SUCCESS

Member 2 contributed 332 new test cases.

Validation command:

```bash
mvn clean test
```

## 11. Pending Integration Tasks

- Replace temporary expression and identifier rules.
- Coordinate shared binding and initializer rules.
- Validate expression precedence and comma handling.
- Coordinate comment handling during parsing.
- Confirm the scope of object method definitions.
- Update parse-tree assertions if the integrated grammar changes their structure.
- Run full-program integration tests.
- Run the complete Maven test suite before merging.

## 12. Current Status

Independent implementation and testing are complete within the implemented scope.

The branch is available for team review but is not yet ready for merging into main because temporary dependencies remain.