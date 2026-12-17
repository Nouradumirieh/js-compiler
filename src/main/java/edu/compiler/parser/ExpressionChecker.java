package edu.compiler.parser;

import edu.compiler.errors.CompilerError;
import edu.compiler.errors.ErrorCategory;
import edu.compiler.lexer.JavaScriptParser;
import edu.compiler.lexer.JavaScriptParserBaseListener;
import org.antlr.v4.runtime.Token;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Checks that the grammar alone cannot express. It walks the finished parse tree once.
 *
 * Why not in the grammar? The grammar follows the professor's precedence table with ONE
 * left-recursive expression rule. That rule accepts a few things real JavaScript rejects, and
 * writing them into the grammar would need many extra rules. So the grammar stays simple and this
 * class rejects them with a clear message:
 *
 *   1. -2 ** 2        unary operator directly before **
 *   2. a ?? b || c    ?? mixed with && or || without parentheses
 *   3. 1 = a          invalid assignment target (also 1++ and ++1)
 *   4. await x        'await' outside an async function (a plain inner function resets this)
 *
 * It runs only when ANTLR found no syntax error, because a damaged tree could give confusing
 * extra messages.
 */
public final class ExpressionChecker extends JavaScriptParserBaseListener {

    private final List<CompilerError> errors = new ArrayList<>();

    /** One entry per enclosing function; true = that function is async. Top level = empty. */
    private final Deque<Boolean> functionContext = new ArrayDeque<>();

    public List<CompilerError> errors() {
        return Collections.unmodifiableList(errors);
    }

    // ---- 1. unary operator before ** ----------------------------------------------------

    @Override
    public void enterPowerExpr(JavaScriptParser.PowerExprContext ctx) {
        JavaScriptParser.ExpressionContext left = ctx.expression(0);
        if (left instanceof JavaScriptParser.UnaryExprContext
                || left instanceof JavaScriptParser.AwaitExprContext) {
            report(ctx.OP_EXPONENT().getSymbol(),
                    "Unary operator '" + left.getStart().getText()
                            + "' cannot be the left operand of '**'; add parentheses");
        }
    }

    // ---- 2. ?? mixed with && or || ------------------------------------------------------

    @Override
    public void enterNullishExpr(JavaScriptParser.NullishExprContext ctx) {
        for (JavaScriptParser.ExpressionContext side : ctx.expression()) {
            if (side instanceof JavaScriptParser.LogicalAndExprContext
                    || side instanceof JavaScriptParser.LogicalOrExprContext) {
                report(ctx.OP_NULLISH_COALESCING().getSymbol(),
                        "'??' cannot be mixed with '&&' or '||' without parentheses");
                return;
            }
        }
    }

    // ---- 3. assignment targets ----------------------------------------------------------

    @Override
    public void enterAssignExpr(JavaScriptParser.AssignExprContext ctx) {
        JavaScriptParser.ExpressionContext target = ctx.expression(0);
        // only plain '=' may assign to a pattern: [a, b] = ...   ({a} = ...)
        boolean plain = ctx.assignmentOperator().OP_ASSIGN() != null;
        if (!isValidTarget(target, plain)) {
            report(target.getStart(), "Invalid left-hand side in assignment");
        }
    }

    @Override
    public void enterPostfixExpr(JavaScriptParser.PostfixExprContext ctx) {
        if (!isValidTarget(ctx.expression(), false)) {
            report(ctx.expression().getStart(), "Invalid left-hand side expression in postfix operation");
        }
    }

    @Override
    public void enterPrefixExpr(JavaScriptParser.PrefixExprContext ctx) {
        if (!isValidTarget(ctx.expression(), false)) {
            report(ctx.expression().getStart(), "Invalid left-hand side expression in prefix operation");
        }
    }

    /** A name, a.b, a[i], super.x, super[k] (parentheses allowed), or a pattern when allowed. */
    private static boolean isValidTarget(JavaScriptParser.ExpressionContext e, boolean allowPattern) {
        if (e instanceof JavaScriptParser.ParenExprContext paren) {
            return isValidTarget(paren.expression(), false);
        }
        if (e instanceof JavaScriptParser.MemberDotExprContext
                || e instanceof JavaScriptParser.IndexExprContext
                || e instanceof JavaScriptParser.SuperIndexExprContext) {
            return true;
        }
        if (e instanceof JavaScriptParser.PrimaryExprContext primary) {
            JavaScriptParser.PrimaryExpressionContext p = primary.primaryExpression();
            if (p.identifierReference() != null || p.superProperty() != null) {
                return true;
            }
            return allowPattern && (p.arrayLiteral() != null || p.objectLiteral() != null);
        }
        return false;
    }

    // ---- 4. await only inside async functions -------------------------------------------

    @Override
    public void enterAwaitExpr(JavaScriptParser.AwaitExprContext ctx) {
        if (functionContext.isEmpty() || !functionContext.peek()) {
            report(ctx.KW_AWAIT().getSymbol(), "'await' is only valid inside an async function");
        }
    }

    @Override public void enterFunctionDeclaration(JavaScriptParser.FunctionDeclarationContext c) { functionContext.push(false); }
    @Override public void exitFunctionDeclaration(JavaScriptParser.FunctionDeclarationContext c) { functionContext.pop(); }

    @Override public void enterFunctionExpression(JavaScriptParser.FunctionExpressionContext c) { functionContext.push(false); }
    @Override public void exitFunctionExpression(JavaScriptParser.FunctionExpressionContext c) { functionContext.pop(); }

    @Override public void enterAsyncFunctionDeclaration(JavaScriptParser.AsyncFunctionDeclarationContext c) { functionContext.push(true); }
    @Override public void exitAsyncFunctionDeclaration(JavaScriptParser.AsyncFunctionDeclarationContext c) { functionContext.pop(); }

    @Override public void enterAsyncFunctionExpression(JavaScriptParser.AsyncFunctionExpressionContext c) { functionContext.push(true); }
    @Override public void exitAsyncFunctionExpression(JavaScriptParser.AsyncFunctionExpressionContext c) { functionContext.pop(); }

    /** async arrow: await allowed. Plain arrow: not allowed, even inside an async function. */
    @Override public void enterArrowFunction(JavaScriptParser.ArrowFunctionContext c) { functionContext.push(c.asyncArrowFunction() != null); }
    @Override public void exitArrowFunction(JavaScriptParser.ArrowFunctionContext c) { functionContext.pop(); }

    @Override public void enterOrdinaryClassMethod(JavaScriptParser.OrdinaryClassMethodContext c) { functionContext.push(c.KW_ASYNC() != null); }
    @Override public void exitOrdinaryClassMethod(JavaScriptParser.OrdinaryClassMethodContext c) { functionContext.pop(); }

    @Override public void enterGetterMethod(JavaScriptParser.GetterMethodContext c) { functionContext.push(false); }
    @Override public void exitGetterMethod(JavaScriptParser.GetterMethodContext c) { functionContext.pop(); }

    @Override public void enterSetterMethod(JavaScriptParser.SetterMethodContext c) { functionContext.push(false); }
    @Override public void exitSetterMethod(JavaScriptParser.SetterMethodContext c) { functionContext.pop(); }

    @Override public void enterClassField(JavaScriptParser.ClassFieldContext c) { functionContext.push(false); }
    @Override public void exitClassField(JavaScriptParser.ClassFieldContext c) { functionContext.pop(); }

    // ---- helper -------------------------------------------------------------------------

    private void report(Token at, String message) {
        errors.add(new CompilerError(ErrorCategory.SYNTACTICAL, message,
                at.getLine(), at.getCharPositionInLine(), at.getText()));
    }
}
