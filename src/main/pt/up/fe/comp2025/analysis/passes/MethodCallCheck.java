package pt.up.fe.comp2025.analysis.passes;

import pt.up.fe.comp.jmm.analysis.table.Symbol;
import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.comp.jmm.report.Stage;
import pt.up.fe.comp2025.analysis.AnalysisVisitor;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.specs.util.SpecsCheck;

import java.util.List;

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
        addVisit(Kind.THIS_EXPR, this::visitThisExpr);
        addVisit(Kind.CALL_EXPR, this::visitCallExpr);
    }

    private Void visitThisExpr(JmmNode thisNode, SymbolTable table) {
        //check if this is being used in a static context

        if(currentMethod.equals("main")){
            var message = String.format("Cannot use 'this' in a static context");
            addReport(Report.newError(
                    Stage.SEMANTIC,
                    thisNode.getLine(),
                    thisNode.getColumn(),
                    message,
                    null)
            );
        }

        return null;
    }

    private Void visitMethodDecl(JmmNode method, SymbolTable table) {
        currentMethod = method.get("name");
        return null;
    }

    private Void visitCallExpr(JmmNode callNode, SymbolTable table) {

        TypeUtils t = new TypeUtils(table);

        //size of function being called
        String functionName = callNode.get("name");
        //must check if is imported
        //very bad
        Type parent = t.getExprType(callNode.getChild(0),currentMethod);
        boolean imported = (boolean) parent.getObject("isImported");
        if(imported)return null;

        if(!table.getMethods().contains(functionName)){

            var message = String.format("Method %s does not exist in class %s", functionName, table.getClassName());
            addReport(Report.newError(
                    Stage.SEMANTIC,
                    callNode.getLine(),
                    callNode.getColumn(),
                    message,
                    null)
            );
            return null;
        }
        List<Symbol> params = table.getParameters(functionName);

        List<JmmNode> lastChildren = callNode.getChildren().subList(callNode.getChildren().size() - params.size(), callNode.getChildren().size());

        //check if lastchildrentype = params type;
        //incomplete it must work with varargs
        if (!params.isEmpty() && (boolean) params.getLast().getType().getObject("isVariadic")) {
            if((params.size()-1) != (lastChildren.size()-1)){
                var message = String.format("Method %s does not exist in class %s", functionName, table.getClassName());
                addReport(Report.newError(
                        Stage.SEMANTIC,
                        callNode.getLine(),
                        callNode.getColumn(),
                        message,
                        null)
                );
            }

            for(int i = 0; i < lastChildren.size()-1; i++) {
                Type paramType = params.get(i).getType();
                Type lastChildType = t.getExprType(lastChildren.get(i), currentMethod);
                if (!paramType.equals(lastChildType)) {
                    // Create error report
                    var message = String.format("Method %s does not exist in class %s", "s","s");
                    addReport(Report.newError(
                            Stage.SEMANTIC,
                            callNode.getLine(),
                            callNode.getColumn(),
                            message,
                            null)
                    );
                }
            }

            //for the varidic
            for(int i = lastChildren.size()-1; i < lastChildren.size(); i++) {
                String paramType = params.getLast().getType().getName();
                String lastChildType = t.getExprType(lastChildren.get(i), currentMethod).getName();
                if (!paramType.equals(lastChildType)) {
                    // Create error report
                    var message = String.format("Method %s does not exist in class %s", "s","s");
                    addReport(Report.newError(
                            Stage.SEMANTIC,
                            callNode.getLine(),
                            callNode.getColumn(),
                            message,
                            null)
                    );
                }
            }
        }else {


            for (int i = 0; i < lastChildren.size(); i++) {
                Type paramType = params.get(i).getType();
                Type lastChildType = t.getExprType(lastChildren.get(i), currentMethod);
                if (!paramType.equals(lastChildType)) {
                    // Create error report
                    var message = String.format("Method %s does not exist in class %s", "s", "s");
                    addReport(Report.newError(
                            Stage.SEMANTIC,
                            callNode.getLine(),
                            callNode.getColumn(),
                            message,
                            null)
                    );
                }
            }


            return null;
        }
        return null;
    }
}
