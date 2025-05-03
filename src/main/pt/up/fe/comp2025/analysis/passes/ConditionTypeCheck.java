package pt.up.fe.comp2025.analysis.passes;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.comp.jmm.report.Stage;
import pt.up.fe.comp2025.analysis.AnalysisVisitor;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;

/**
 * Checks if the type of the expression in a return statement is compatible with the method return type.
 *
 * @author JBispo
 */
public class ConditionTypeCheck extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.IF_STMT, this::visitIfStmt);
        addVisit(Kind.WHILE_STMT, this::visitWhileStmt); // while_stmt
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitIfStmt(JmmNode ifNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);
        Type cond = t.getExprType(ifNode.getChild(0));
        if (!"boolean".equals(cond.getName())) {
            var message = String.format("If condition is not boolean: %s", cond.getName());
            addReport(Report.newError(
                    Stage.SEMANTIC,
                    ifNode.getLine(),
                    ifNode.getColumn(),
                    message,
                    null)
            );
        }
        return null;
    }

    private Void visitWhileStmt(JmmNode whileNode, SymbolTable table) {
        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);
        Type cond = t.getExprType(whileNode.getChild(0));
        if (!"boolean".equals(cond.getName())) {
            var message = String.format("While condition is not boolean: %s", cond.getName());
            addReport(Report.newError(
                    Stage.SEMANTIC,
                    whileNode.getLine(),
                    whileNode.getColumn(),
                    message,
                    null));}
        return null;
    }



}
