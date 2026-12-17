package edu.compiler.app;

import edu.compiler.io.SourceLoader;
import edu.compiler.lexer.LexicalAnalyzer;
import edu.compiler.model.LexicalAnalysisResult;
import edu.compiler.model.SyntaxAnalysisResult;
import edu.compiler.parser.SyntaxAnalyzer;
import edu.compiler.report.PlainTextReportFormatter;
import edu.compiler.report.SyntaxReportFormatter;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Command-line entry point: wires the pieces together and contains no language logic.
 *
 *   Phase 1 (default):  load file (io) -> analyze (lexer)  -> format (report) -> print
 *   Phase 2 (--parse):  load file (io) -> analyze (parser) -> format (report) -> print
 *
 * Usage: Main [--rules] [--parse] [--tree] <file.js>
 *   --rules  (lexer output) also print the lexer rule name of each token
 *   --parse  run the parser too and print the syntax report (lexical + syntax errors, PASSED/FAILED)
 *   --tree   (with --parse) also print the parse tree
 *
 * Exit codes: 0 = analysis done (errors are reported in the output, not by the exit code),
 * 1 = the file could not be read, 2 = wrong usage.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean showRules = false;
        boolean parse = false;
        boolean showTree = false;
        String file = null;
        for (String arg : args) {
            switch (arg) {
                case "--rules" -> showRules = true;
                case "--parse" -> parse = true;
                case "--tree" -> showTree = true;
                default -> {
                    if (arg.startsWith("--") || file != null) {
                        usage();
                    }
                    file = arg;
                }
            }
        }
        if (file == null || (showTree && !parse) || (showRules && parse)) {
            usage();
        }

        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try {
            String source = new SourceLoader().load(Path.of(file));
            if (parse) {
                SyntaxAnalysisResult result = new SyntaxAnalyzer().analyze(source);
                out.print(new SyntaxReportFormatter(showTree).format(result));
            } else {
                LexicalAnalysisResult result = new LexicalAnalyzer().analyze(source);
                out.print(new PlainTextReportFormatter(showRules).format(result));
            }
        } catch (IOException e) {
            System.err.println("Cannot read '" + file + "': " + e.getMessage());
            System.exit(1);
        }
    }

    private static void usage() {
        System.err.println("Usage: Main [--rules] <file.js>   |   Main --parse [--tree] <file.js>");
        System.exit(2);
    }
}
