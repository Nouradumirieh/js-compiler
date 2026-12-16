package edu.compiler.model;

import edu.compiler.errors.CompilerError;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.List;

/**
 * What the syntax phase returns: the parse tree, its text form, and every error found
 * (lexical + syntax + the extra tree checks), sorted by position.
 *
 * ANTLR recovers from errors and still builds a (partial) tree, so success is decided by the
 * error list and never by the tree.
 */
public record SyntaxAnalysisResult(ParseTree tree, String treeText, List<CompilerError> errors) {

    public SyntaxAnalysisResult {
        errors = List.copyOf(errors);
    }

    public boolean success() {
        return errors.isEmpty();
    }
}
