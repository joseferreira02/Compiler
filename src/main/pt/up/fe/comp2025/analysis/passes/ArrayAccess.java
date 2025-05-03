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
public class ArrayAccess extends AnalysisVisitor {

    private String currentMethod;

    @Override
    public void buildVisitor() {
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.ARRAY_EXPR, this::visitArrayExpr);
        addVisit(Kind.ARRAY_ACCESS_EXPR, this::visitArrayAccessExpr);

    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private  Void visitArrayAccessExpr(JmmNode arrayAccessNode, SymbolTable table){
        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);

        Type array = t.getExprType(arrayAccessNode.getChild(0));
        Type access = t.getExprType(arrayAccessNode.getChild(1));

        Boolean cond = true;

        if(!access.getName().equals("int"))cond = false;

        if(!array.isArray()) cond = false;
        if(arrayAccessNode.getChildren().size() > 2) cond = false;

        if(cond)return null;

        var message = String.format("Operation %s is impossible", "Array Access");
        addReport(Report.newError(
                Stage.SEMANTIC,
                arrayAccessNode.getLine(),
                arrayAccessNode.getColumn(),
                message,
                null)
        );

        return null;


    }

    private Void visitArrayExpr(JmmNode arrayNode , SymbolTable table){
        TypeUtils t = new TypeUtils(table);
        t.setCurrentMethod(this.currentMethod);

        Type parent = t.getExprType(arrayNode.getChild(0));


        for(JmmNode child : arrayNode.getChildren()){
            Type childType = t.getExprType(child);
            if(!parent.equals(childType) && !Boolean.TRUE.equals(childType.getObject("isImported"))){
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
}
