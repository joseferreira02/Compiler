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
public class BinaryExprError extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.BINARY_EXPR, this::visitBinary);
        addVisit(Kind.ARRAY_EXPR, this::visitArrayExpr);
        addVisit(Kind.ASSIGN_STMT, this::visitAssignStmt);

    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitArrayExpr(JmmNode arrayNode , SymbolTable table){
        TypeUtils t = new TypeUtils(table);

        Type parent = t.getExprType(arrayNode.getParent());

        for(JmmNode child : arrayNode.getChildren()){
            Type childType = t.getExprType(child,this.currentMethod);
            if(!parent.equals(childType)){
                // Create error report
                var message = String.format("Operation %s is impossible", "arrayNodeOp");
                addReport(Report.newError(
                        Stage.SEMANTIC,
                        arrayNode.getLine(),
                        arrayNode.getColumn(),
                        message,
                        null)
                );

                return null;
            }
        }
        return null;
    }


    private Void visitAssignStmt(JmmNode assignmentNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);

        Type variable = t.getExprType(assignmentNode.getChildren().get(0), this.currentMethod);
        Type value = t.getExprType(assignmentNode.getChildren().get(1), this.currentMethod);

        if(variable.equals(value)) return null;

        // Create error report
        var message = String.format("Operation %s is impossible", "GHJK");
        addReport(Report.newError(
                Stage.SEMANTIC,
                assignmentNode.getLine(),
                assignmentNode.getColumn(),
                message,
                null)
        );

        return null;
    }

    private Void visitBinary(JmmNode binaryNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);

        var binaryNodeOp = binaryNode.get("op");

        // Check if exists a parameter or variable declaration with the same name as the variable reference
        Type left = t.getExprType(binaryNode.getChildren().get(0), this.currentMethod);
        Type right = t.getExprType(binaryNode.getChildren().get(1), this.currentMethod);
        Type opType = t.getExprType(binaryNode, this.currentMethod);

        if (left.equals(right) && right.equals(opType)) return null;


        // Create error report
        var message = String.format("Operation %s is impossible", binaryNodeOp);
        addReport(Report.newError(
                Stage.SEMANTIC,
                binaryNode.getLine(),
                binaryNode.getColumn(),
                message,
                null)
        );

        return null;
    }


}
