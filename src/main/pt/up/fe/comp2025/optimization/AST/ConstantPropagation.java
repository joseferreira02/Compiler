
package pt.up.fe.comp2025.optimization.AST;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.ast.AJmmVisitor;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;

import java.util.*;

public class ConstantPropagation extends AJmmVisitor<SymbolTable, Boolean> {
    private HashMap<String, Integer> knownConsts = new HashMap<>();
    private final Stack<Set<String>> scopeInvalidations = new Stack<>();
    private String curr;
    private boolean isInsideConditional = false;

    private boolean trackAssignsOnly = false;   //

    public ConstantPropagation() {
        this.setDefaultVisit(this::defaultVisitor);
    }


    @Override
    protected void buildVisitor() {
        addVisit(Kind.VAR_REF_EXPR, this::visitVarRefExpr);
        addVisit(Kind.METHOD_DECL, this::visitMethodDecl);
        addVisit(Kind.ASSIGN_STMT, this::visitAssign);
        addVisit(Kind.WHILE_STMT, this::visitWhile);
        addVisit(Kind.IF_STMT, this::visitIf);
    }

    protected Boolean defaultVisitor(JmmNode node, SymbolTable table) {
        boolean changed = false;
        for (JmmNode child : node.getChildren()) {
            changed |= visit(child, table);
        }
        return changed;
    }

    private void invalidateConstant(String id) {
        if (!scopeInvalidations.isEmpty()) {
            scopeInvalidations.peek().add(id);
        }
    }

    private void dropInvalidatedConsts(Set<String> toRemove) {
        for (String value : toRemove) {
            this.knownConsts.remove(value);  // Make the value unknown (just came out of a conditional statement)
        }
    }

    private Boolean visitAssign(JmmNode stmt, SymbolTable table) {
        JmmNode lhs = stmt.getChild(0);

        if (!lhs.getKind().equals("VarRefExpr")) {
            return false;
        }

        String varName = lhs.get("name");
        if (trackAssignsOnly) {

            invalidateConstant(varName);
            return false;
        }
        if (isInsideConditional) {
            invalidateConstant(varName);
        }

        JmmNode right = stmt.getChild(0);
        Boolean res = visit(right, table);


        Kind rhsKind = Kind.fromString(right.getKind());
        switch (rhsKind) {
            case INTEGER_LITERAL -> knownConsts.put(varName, Integer.parseInt(right.get("value")));
            case BOOLEAN_LITERAL -> knownConsts.put(varName, "true".equals(right.get("value")) ? 1 : 0);
            default -> knownConsts.remove(varName);
        }
        return res;
    }

    private Boolean visitVarRefExpr(JmmNode varRef, SymbolTable table) {
        if (trackAssignsOnly) return false;

        String id = varRef.get("name");
        TypeUtils typeUtils = new TypeUtils(table);
        typeUtils.setCurrentMethod(curr);

        if (knownConsts.containsKey(id)) {
            var intType = typeUtils.newIntType();
            var boolType = typeUtils.newBoolType();
            var expectedType = typeUtils.getExprType(varRef);

            JmmNode replacement;
            if (intType.equals(expectedType)) {
                replacement = Helper.generateNewIntLiteral(knownConsts.get(id));
            }
            else if (boolType.equals(expectedType)) {
                replacement = Helper.generateNewBoolLiteral(knownConsts.get(id) != 0);
            }
            else return false;

            varRef.replace(replacement);
            knownConsts.put(id, knownConsts.get(id));

            return true;
        }
        return false;
    }

    private Boolean visitMethodDecl(JmmNode methodDecl, SymbolTable table) {
        knownConsts.clear();
        curr = methodDecl.get("name");

        Boolean updated = false;
        for (JmmNode child : methodDecl.getChildren()) {
            updated |= visit(child, table);
        }
        return updated;
    }
    private Boolean visitWhile(JmmNode whileNode, SymbolTable table) {
        if (trackAssignsOnly) {
            return defaultVisitor(whileNode, table);
        }

        boolean updated = false;

        trackAssignsOnly = true;
        scopeInvalidations.push(new HashSet<>());

        for (JmmNode node : whileNode.getChildren()) {
            updated |= visit(node, table);
        }

        var invalid = scopeInvalidations.pop();
        dropInvalidatedConsts(invalid);

        trackAssignsOnly = false;

        for (JmmNode node : whileNode.getChildren()) {
            updated |= visit(node, table);
        }

        dropInvalidatedConsts(invalid);

        return updated;
    }
    private Boolean visitIf(JmmNode ifNode, SymbolTable table) {
        if (trackAssignsOnly) {
            return defaultVisitor(ifNode, table);
        }

        boolean updated = false;
        var oldConsts = new HashMap<>(knownConsts);
        var previousConditionState = isInsideConditional;

        isInsideConditional = true;
        scopeInvalidations.push(new HashSet<>());

        updated |= visit(ifNode.getChild(0), table); // condition
        updated |= visit(ifNode.getChild(1), table); // if branch

        knownConsts = oldConsts; // restore before visiting else
        updated |= visit(ifNode.getChild(2), table); // else branch

        dropInvalidatedConsts(scopeInvalidations.pop());
        isInsideConditional = previousConditionState;

        return updated;
    }
}

