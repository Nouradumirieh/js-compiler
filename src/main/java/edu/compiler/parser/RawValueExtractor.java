package edu.compiler.parser;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.misc.Interval;
import edu.compiler.lexer.JavaScriptParser;

public class RawValueExtractor {

    public static String extractTemplateRaw(
            JavaScriptParser.TemplateLiteralContext context) {

        CharStream source = context.getStart().getInputStream();

        int start = context.getStart().getStartIndex();
        int end = context.getStop().getStopIndex();

        String original = source.getText(
                Interval.of(start, end)
        );

        return original.substring(1, original.length() - 1);
    }
}