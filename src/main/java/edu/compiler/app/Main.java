package edu.compiler.app;

import edu.compiler.io.SourceLoader;
import edu.compiler.lexer.LexicalAnalyzer;
import edu.compiler.model.LexicalAnalysisResult;
import edu.compiler.report.PlainTextReportFormatter;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Command-line entry point: wires the pieces together and contains no language logic.
 *
 *   load file (io) -> analyze (lexer) -> format (report) -> print
 *
 * Exit codes: 0 = analysis done (lexical errors are reported in the output, not by the exit code),
 * 1 = the file could not be read, 2 = wrong usage.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
         boolean showRules = args.length == 2 && args[0].equals("--rules");
        if (args.length != 1 && !showRules) {
            System.err.println("Usage: Main [--rules] <file.js>");
            System.exit(2);
        }
                String file = args[args.length - 1];

        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        try {
            String source = new SourceLoader().load(Path.of(file));
            LexicalAnalysisResult result = new LexicalAnalyzer().analyze(source);
            out.print(new PlainTextReportFormatter(showRules).format(result));
        } catch (IOException e) {
            System.err.println("Cannot read '" + file + "': " + e.getMessage());
            System.exit(1);
        }
    }
}
