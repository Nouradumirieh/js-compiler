# js-compiler

JavaScript (ECMAScript 2025) compiler project, built with Java, ANTLR 4.13.2 and Maven.
**Phase 1: lexical analysis** (this phase).

## Status

The pipeline works end to end, but the grammar only knows identifiers and whitespace.
Everything else in `JavaScriptLexer.g4` is a marked, empty section waiting for its owner.
Nothing beyond what has tests may be claimed as supported.

## Setup (every teammate, once)

1. **JDK 17 or newer**: `java -version` and `javac -version` must both work.
2. **Maven 3.9+**: `mvn -v` must work (it also shows which Java Maven uses).
3. VS Code with the recommended extensions (Extension Pack for Java, ANTLR4 grammar support).
   Open the folder that contains `pom.xml`.

## Daily commands

```
mvn test                                   # generate the lexer, compile, run all tests
mvn -q compile exec:java -Dexec.args="samples/pdf-examples.js"    # run on a JavaScript file
```

Maven generates the lexer from the grammar on every build, so editing the `.g4` file never
leaves stale generated code. Until the first build, VS Code shows red errors about
`JavaScriptLexer`: it does not exist before Maven generates it. Run `mvn compile`, then in
VS Code run "Java: Clean Java Language Server Workspace" if the errors stay.

## Project structure

```
src/main/antlr4/edu/compiler/lexer/JavaScriptLexer.g4   the only place tokens are defined
src/main/java/edu/compiler/
    app/      Main: wires the pieces together, no language logic
    io/       SourceLoader: reads a file (UTF-8, strips BOM), knows nothing about ANTLR
    lexer/    LexicalAnalyzer (entry point), LexerFactory, TokenCategoryResolver
    errors/   LexicalError, ErrorKind, LexicalErrorCollector (the only class that touches ANTLR's error API)
    model/    LexToken, TokenCategory, LexicalAnalysisResult: plain data
    report/   PlainTextReportFormatter: the PDF's output format
    parser/   reserved for Phase 2
src/test/java/...                                        tests, same packages
samples/                                                 JavaScript inputs, including the PDF examples
target/                                                  Maven output (not in Git)
```

Dependency rules (keep them; no tool enforces them yet):

- `app` may use everything; nothing uses `app`.
- `model` uses only `errors`. `errors` uses nothing of ours. `io` uses nothing of ours.
- `lexer` uses `model` and `errors`. `report` uses `model` and `errors`, never `lexer` or ANTLR.
- `parser` (later) uses `lexer.LexerFactory`, never `report`.

## How tokens get their printed type

The grammar has fine-grained tokens that the parser will need later; the report prints a coarse
category. The category comes from the token's name (see the header of the `.g4` file):
`KW_IF` is a KEYWORD, `OP_PLUS` an OPERATOR, `PUNCT_LPAREN` PUNCTUATION, and names such as
`INTEGER` or `IDENTIFIER` are categories themselves. A new token with a bad name makes
`TokenCategoryCoverageTest` fail.

## Output format (from the assignment PDF)

```
--- Tokens Found ---
Text: [lexeme] -> Type: TYPE (line:column)
--- Lexical Errors: N ---
Error at line:column message
```

Positions: lines start at 1, columns at 0 (ANTLR's convention). Both points (column base and
the order of line and column) are marked as questions for the TA; each is changed in one place
(`LexicalAnalyzer` and `PlainTextReportFormatter.position()`).

## Team workflow

- **One branch per person or task**, merged by pull request; never commit to `main` directly.
- **The `.g4` file is the hot spot.** Edit only your own section, commit small, pull often.
- **Never commit `target/`**, and never edit generated code. If something looks broken:
  `mvn clean test`.
- **Never add a `package` line to a grammar** or move the `.g4` out of
  `src/main/antlr4/edu/compiler/lexer/`: the generated package comes from that folder path.
- **Every token you add needs a test** (a positive case and, where relevant, a near-miss such
  as `info` vs `in`).
- Line endings are forced to LF by `.gitattributes`, so positions are identical on Windows,
  macOS and Linux.
