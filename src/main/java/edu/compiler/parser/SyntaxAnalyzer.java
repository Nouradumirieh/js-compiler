package edu.compiler.parser;

import edu.compiler.errors.CompilerError;
import edu.compiler.errors.LexicalError;
import edu.compiler.errors.LexicalErrorCollector;
import edu.compiler.errors.SyntaxErrorCollector;
import edu.compiler.lexer.JavaScriptLexer;
import edu.compiler.lexer.JavaScriptParser;
import edu.compiler.lexer.LexerFactory;
import edu.compiler.model.SyntaxAnalysisResult;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The main entry point of the syntax phase: source text in, parse tree and all errors out.
 *
 *   text -> lexer -> tokens -> parser -> tree -> ExpressionChecker (on each healthy statement)
 *
 * Like LexicalAnalyzer it reads no files and prints nothing, so tests can call it with strings.
 * Lexical errors (from the lexer) and syntax errors (from the parser and the checker) end up in
 * ONE list, sorted by position.
 */
public final class SyntaxAnalyzer {

    public SyntaxAnalysisResult analyze(String source) {
        LexicalErrorCollector lexicalErrors = new LexicalErrorCollector();
        JavaScriptLexer lexer = LexerFactory.create(source);
        lexer.addErrorListener(lexicalErrors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        SyntaxErrorCollector syntaxErrors = new SyntaxErrorCollector();
        JavaScriptParser parser = ParserFactory.create(tokens);
        parser.addErrorListener(syntaxErrors);

        JavaScriptParser.ProgramContext tree = parser.program();

        // The parser pulls tokens on demand, so the lexer's errors are complete only now.
        List<CompilerError> all = new ArrayList<>();
        for (LexicalError error : lexicalErrors.errors()) {
            all.add(CompilerError.fromLexical(error, textAt(source, error.line(), error.column())));
        }
        all.addAll(syntaxErrors.errors());

        // The extra checks run statement by statement. A statement that ANTLR had to repair has a
        // damaged tree, so it is skipped (its syntax error is already reported); the healthy
        // statements around it are still checked, so one bad line does not hide the others.
        ExpressionChecker checker = new ExpressionChecker();
        for (JavaScriptParser.StatementContext statement : tree.statement()) {
            if (!hasSyntaxError(statement)) {
                ParseTreeWalker.DEFAULT.walk(checker, statement);
            }
        }
        all.addAll(checker.errors());

        all.sort(Comparator.comparingInt(CompilerError::line).thenComparingInt(CompilerError::column));
        return new SyntaxAnalysisResult(tree, tree.toStringTree(parser), all);
    }

    /** True if ANTLR had to recover anywhere inside this subtree (error node, or a failed rule). */
    private static boolean hasSyntaxError(ParseTree node) {
        if (node instanceof ErrorNode) {
            return true;
        }
        if (node instanceof ParserRuleContext rule && rule.exception != null) {
            return true;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            if (hasSyntaxError(node.getChild(i))) {
                return true;
            }
        }
        return false;
    }

    /** The word-like text that starts at (line, column): up to the next whitespace, at most 30 chars. */
    static String textAt(String source, int line, int column) {
        String[] lines = source.split("\r?\n", -1);
        if (line < 1 || line > lines.length) {
            return "";
        }
        String text = lines[line - 1];
        int codePoints = text.codePointCount(0, text.length());
        if (column < 0 || column >= codePoints) {
            return "";
        }
        int start = text.offsetByCodePoints(0, column);
        int end = start;
        while (end < text.length() && !Character.isWhitespace(text.charAt(end)) && end - start < 30) {
            end++;
        }
        return text.substring(start, end);
    }
}
