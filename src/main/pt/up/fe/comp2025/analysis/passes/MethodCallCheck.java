package pt.up.fe.comp2025.analysis.passes;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.comp.jmm.report.Stage;
import pt.up.fe.comp2025.analysis.AnalysisVisitor;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.specs.util.SpecsCheck;

/**
 * Checks if the type of the expression in a return statement is compatible with the method return type.
 *
 * @author JBispo
 */
public class MethodCallCheck extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.CALL_EXPR, this::visitCallExpr);
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitCallExpr(JmmNode callNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);

        Type classType = t.getExprType(callNode.getChild(0),currentMethod);

        boolean condition = (boolean) classType.getObject("isImported") || (classType.getName().equals(table.getClassName()) && table.getMethods().contains(callNode.get("name")));

        if(condition)return null;

        // Create error report
            var message = String.format("Method %s does not exist in class %s", "s","s");
            addReport(Report.newError(
                    Stage.SEMANTIC,
                    callNode.getLine(),
                    callNode.getColumn(),
                    message,
                    null)
            );

        return null;

    }
}
