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
public class ReturnTypeCheck extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.RETURN_STMT, this::visitReturnStmt);
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitReturnStmt(JmmNode returnNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);

        Type returnType = t.getExprType(returnNode.getChild(0),currentMethod);
        Type methodReturnType = table.getReturnType(currentMethod);

        if(returnType.equals(methodReturnType))return null;
        if(Boolean.TRUE.equals(returnType.getObject("isImported")))return null;

        // Create error report
        var message = String.format("Operation %s is impossible", "Return");
        addReport(Report.newError(
                Stage.SEMANTIC,
                returnNode.getLine(),
                returnNode.getColumn(),
                message,
                null)
        );

        return null;
    }




}
