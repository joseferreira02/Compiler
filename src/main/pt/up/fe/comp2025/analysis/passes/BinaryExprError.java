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
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitBinary(JmmNode binaryNode, SymbolTable table) {        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);

        var binaryNodeOp = binaryNode.get("op");

        // Check if exists a parameter or variable declaration with the same name as the variable reference
        Type left = t.getExprType(binaryNode.getChildren().get(0));
        Type right = t.getExprType(binaryNode.getChildren().get(1));
        Type opType = t.getExprType(binaryNode);

        // Special handling for relational operators (<, <=, >, >=)
        if (binaryNodeOp.equals("<") || binaryNodeOp.equals("<=") || binaryNodeOp.equals(">") || binaryNodeOp.equals(">=")) {
            if ("int".equals(left.getName()) && "int".equals(right.getName())) {
                return null; // Valid operation
            }
        } else {
            Boolean leftOp = Boolean.TRUE.equals(left.getObject("isImported")) || left.equals(opType);
            Boolean rightOp = Boolean.TRUE.equals(right.getObject("isImported")) || right.equals(opType);
            
            Boolean condition = leftOp && rightOp;
            
            if(Boolean.TRUE.equals(right.getObject("isImported")) || Boolean.TRUE.equals(left.getObject("isImported"))) condition = false;
            
            if(condition) return null;
        }

        Boolean leftOp = Boolean.TRUE.equals(left.getObject("isImported")) || left.equals(opType);
        Boolean rightOp = Boolean.TRUE.equals(right.getObject("isImported")) || right.equals(opType);

        Boolean condition = leftOp && rightOp;

        if(Boolean.TRUE.equals(right.getObject("isImported")) || Boolean.TRUE.equals(left.getObject("isImported"))) condition = false;
        if(left.getName().equals("int") && right.getName().equals("int") && (binaryNodeOp.equals("<") || binaryNodeOp.equals(">"))) condition = true;

        if(condition) return null;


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
