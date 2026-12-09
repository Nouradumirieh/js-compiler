package edu.compiler.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads a source file into a String. It knows nothing about ANTLR or lexing.
 *
 * Files are read as UTF-8. A leading byte-order mark (U+FEFF, added by some Windows editors)
 * is removed, otherwise it would be reported as an invalid character at line 1, column 0.
 */
public final class SourceLoader {

    private static final char BYTE_ORDER_MARK = '﻿';

    public String load(Path file) throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == BYTE_ORDER_MARK) {
            return text.substring(1);
        }
        return text;
    }
}
