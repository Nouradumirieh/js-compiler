package edu.compiler.parser;
import edu.compiler.lexer.JavaScriptParser;
import edu.compiler.lexer.JavaScriptLexer;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.gui.TreeViewer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Member3TestRunner {
    private static final class ErrorCounter extends BaseErrorListener {
        int count;
        final String kind;
        ErrorCounter(String kind) { this.kind = kind; }
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int column, String message, RecognitionException e) {
            count++;
            System.out.println(kind + " at " + line + ":" + column + " - " + message);
        }
    }

    private static final class Totals {
        int passed, failed, skipped;
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length == 0 ? "valid" : args[0];
        String selected = args.length > 1 ? args[1] : "";
        if (!mode.equals("valid") && !mode.equals("invalid")) {
            throw new IllegalArgumentException("Usage: valid|invalid [case ID]");
        }
        String source = Files.readString(Path.of("samples/member3", mode + ".js"),
                StandardCharsets.UTF_8);
        Totals totals = new Totals();
        boolean found = false;
        if (mode.equals("valid")) {
            // Use actual lexer tokens, not a regex, to locate declarations.
            // Hidden comments cannot interfere with the declaration boundaries.
            JavaScriptLexer lexer = new JavaScriptLexer(CharStreams.fromString(source));
            ErrorCounter errors = new ErrorCounter("File lexical error");
            lexer.removeErrorListeners();
            lexer.addErrorListener(errors);
            CommonTokenStream stream = new CommonTokenStream(lexer);
            stream.fill();
            if (errors.count != 0) {
                System.out.println("Valid file has lexical errors; fix those first.");
                return;
            }
            List<Token> visible = new ArrayList<>();
            for (Token token : stream.getTokens()) {
                if (token.getChannel() == Token.DEFAULT_CHANNEL) visible.add(token);
            }
            int i = 0;
            while (i < visible.size() && visible.get(i).getType() != Token.EOF) {
                Token keyword = visible.get(i);
                if ((keyword.getType() != JavaScriptLexer.KW_LET && keyword.getType() != JavaScriptLexer.KW_VAR)
                        || i + 3 >= visible.size()
                        || visible.get(i + 1).getType() != JavaScriptLexer.IDENTIFIER
                        || visible.get(i + 2).getType() != JavaScriptLexer.OP_ASSIGN) {
                    throw new IllegalArgumentException("Expected simple declaration at line " + keyword.getLine());
                }
                String id = visible.get(i + 1).getText();
                Token first = visible.get(i + 3);
                int j = i + 3;
                int depth = 0;
                for (; j < visible.size(); j++) {
                    int type = visible.get(j).getType();
                    if (type == JavaScriptLexer.TEMPLATE_START) depth++;
                    if (type == JavaScriptLexer.TEMPLATE_END) depth--;
                    if (type == JavaScriptLexer.PUNCT_SEMI_COLON && depth == 0) break;
                    if (type == Token.EOF) break;
                }
                if (j >= visible.size() || visible.get(j).getType() != JavaScriptLexer.PUNCT_SEMI_COLON || j == i + 3) {
                    throw new IllegalArgumentException("Missing initializer or semicolon for " + id);
                }
                // Extract only the initializer, retaining its exact source characters.
                String input = first.getInputStream().getText(org.antlr.v4.runtime.misc.Interval.of(
                        first.getStartIndex(), visible.get(j - 1).getStopIndex()));
                if (selected.isEmpty() || selected.equals(id)) {
                    found = true;
                    if (id.equals("e13")) {
                        // The current temporary expression rule does not support object/member access.
                        totals.skipped++;
                        System.out.println("\nCASE " + id + ": SKIP - requires final object/member-access expression grammar.");
                    } else {
                        run(id, input, true, !selected.isEmpty(), totals);
                    }
                }
                i = j + 1;
            }
        } else {
            // Split BEFORE lexing so unterminated templates cannot swallow the next case.
            Matcher matcher = Pattern.compile("(?m)^// === CASE (\\d+)[^\\r\\n]*(?:\\r\\n|\\n|\\r|$)").matcher(source);
            List<String> ids = new ArrayList<>();
            List<Integer> starts = new ArrayList<>();
            List<Integer> headers = new ArrayList<>();
            while (matcher.find()) {
                ids.add(matcher.group(1));
                starts.add(matcher.end());
                headers.add(matcher.start());
            }
            if (ids.isEmpty()) throw new IllegalArgumentException("No // === CASE markers found.");
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.get(i);
                if (!selected.isEmpty() && !selected.equals(id)) continue;
                found = true;
                int end = i + 1 < ids.size() ? headers.get(i + 1) : source.length();
                String input = source.substring(starts.get(i), end).strip();
                // Remove only the known declaration prefix, leaving malformed literals untouched.
                input = input.replaceFirst("^(?:let|var)\\s+[A-Za-z_$][A-Za-z0-9_$]*\\s*=\\s*", "");
                // Only cases whose template is closed have an external statement semicolon.
                if (List.of("07", "08", "10", "11").contains(id) && input.endsWith(";")) {
                    input = input.substring(0, input.length() - 1);
                }
                run(id, input, false, !selected.isEmpty(), totals);
            }
        }
        if (!found) System.out.println("Case not found: " + selected);
        System.out.printf("%n=== SUMMARY ===%nPassed: %d%nFailed: %d%nSkipped: %d%n",
                totals.passed, totals.failed, totals.skipped);
    }

    private static void run(String id, String input, boolean expectedValid,
                            boolean showTree, Totals totals) {
        System.out.println("\n=== CASE " + id + " ===");
        System.out.println(input);
        JavaScriptLexer lexer = new JavaScriptLexer(CharStreams.fromString(input));
        ErrorCounter lexical = new ErrorCounter("Lexical error");
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexical);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            System.out.printf("%s | %s | Channel: %d%n",
                    lexer.getVocabulary().getDisplayName(token.getType()),
                    escaped(token.getText()), token.getChannel());
        }
        JavaScriptParser parser = new JavaScriptParser(tokens);
        ErrorCounter syntax = new ErrorCounter("Syntax error");
        parser.removeErrorListeners();
        parser.addErrorListener(syntax);
        ParseTree tree = null;
        // Do not build misleading trees from lexically invalid input.
        if (lexical.count == 0) {
            tree = parser.expression();
        }
        boolean complete = tree != null && tokens.LA(1) == Token.EOF;
        boolean valid = lexical.count == 0 && syntax.count == 0 && complete;
        boolean success = valid == expectedValid;
        // For known negative cases, verify the correct error stage as well.
        if (!expectedValid) {
            boolean syntaxCase = List.of("07", "08", "10", "11").contains(id);
            success = syntaxCase ? lexical.count == 0 && syntax.count > 0 : lexical.count > 0;
        }
        if (tree != null) System.out.println(tree.toStringTree(parser));
        System.out.println("Lexical Errors: " + lexical.count);
        System.out.println("Syntax Errors: " + (tree == null ? "not run" : syntax.count));
        System.out.println("Complete Input: " + complete);
        if (valid && input.startsWith("`")) {
            // Extract the same literal again using the typed template context.
            tokens.seek(0);
            JavaScriptParser rawParser = new JavaScriptParser(tokens);
            JavaScriptParser.TemplateLiteralContext template = rawParser.templateLiteral();
            String raw = RawValueExtractor.extractTemplateRaw(template);
            System.out.println("Raw Value: " + escaped(raw));
            if (id.equals("t")) {
                // Accept the actual file's LF or CRLF, but verify every original character.
                String expected = "hello\\\nworld\nAI";
                success &= raw.replace("\r\n", "\n").equals(expected)
                        && raw.equals(input.substring(1, input.length() - 1));
            }
        }
        if (success) totals.passed++; else totals.failed++;
        System.out.println("RESULT: " + (success ? "PASS" : "FAIL"));
        if (showTree && tree != null) {
            TreeViewer viewer = new TreeViewer(Arrays.asList(parser.getRuleNames()), tree);
            viewer.setScale(1.5);
            viewer.open();
        } else if (showTree) {
            System.out.println("No parse tree: lexical errors must be resolved first.");
        }
    }

    private static String escaped(String text) {
        return text == null ? "" : text.replace("\\", "\\\\")
                .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }
}
