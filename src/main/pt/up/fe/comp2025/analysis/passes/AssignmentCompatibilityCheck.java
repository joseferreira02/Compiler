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
public class AssignmentCompatibilityCheck extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.ASSIGN_STMT, this::visitAssignStmt);
        addVisit(Kind.NEW_OBJECT_EXPR, this::visitNewObjectExpr);
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private  Void visitNewObjectExpr(JmmNode objectNode, SymbolTable table){

        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);

        Type classType = t.getExprType(objectNode);

        if(classType!=null)return null;

        // Create error report
        var message = String.format("Operation %s is impossible", "NEW OBJECT");
        addReport(Report.newError(
                Stage.SEMANTIC,
                objectNode.getLine(),
                objectNode.getColumn(),
                message,
                null)
        );

        return null;

    }

    private Void visitAssignStmt(JmmNode assignmentNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);

        Type variable = t.getExprType(assignmentNode.getChildren().get(0));
        Type value = t.getExprType(assignmentNode.getChildren().get(1));

        boolean checkBasicType = variable.equals(value);
        boolean checkImports = Boolean.TRUE.equals(value.getObject("isImported")) || Boolean.TRUE.equals(variable.getObject("isImported"));
        if(variable.getName().equals(table.getClassName()) || value.getName().equals(table.getClassName())){
            checkImports = Boolean.TRUE.equals(value.getObject("isImported")) && Boolean.TRUE.equals(variable.getObject("isImported"));
        }

        boolean condition = checkImports || checkBasicType;


        //boolean condition = Boolean.TRUE.equals(value.getObject("isImported")) || Boolean.TRUE.equals(variable.getObject("isImported")) || variable.equals(value);


        if(condition) return null;


        // Create error report
        var message = String.format("Operation %s is impossible", "ASSIGNMENT");
        addReport(Report.newError(
                Stage.SEMANTIC,
                assignmentNode.getLine(),
                assignmentNode.getColumn(),
                message,
                null)
        );

        return null;
    }
}
