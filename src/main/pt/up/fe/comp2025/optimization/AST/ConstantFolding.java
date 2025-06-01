package pt.up.fe.comp2025.optimization.AST;

import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.ast.PostorderJmmVisitor;
import pt.up.fe.comp2025.ast.Kind;

import java.util.List;
import java.util.function.BiFunction;

public class ConstantFolding extends PostorderJmmVisitor<Void, Boolean> {
    public ConstantFolding() {
        setDefaultValue(() -> false);
    }
    @Override
    protected void buildVisitor() {
        addVisit(Kind.BINARY_EXPR, this::visitBinaryExpr);
        addVisit(Kind.GROUPING, this::visitGrouping);
    }

    @Override
    protected BiFunction<Boolean, List<Boolean>, Boolean> getReduce() {
        return (top, children) -> top || children.stream().reduce(false, Boolean::logicalOr);
    }

    private Boolean visitGrouping(JmmNode grouping, Void unused) {
        JmmNode enclosed = grouping.getChild(0);
        Kind type = Kind.fromString(enclosed.getKind());

        if (type == Kind.INTEGER_LITERAL || type == Kind.BOOLEAN_LITERAL) {
            enclosed.removeParent();
            grouping.replace(enclosed);
            return true;
        }

        return false;
    }

    private Boolean visitBinaryExpr(JmmNode binaryExpr, Void unused) {
        String op = binaryExpr.get("op");
        JmmNode left = binaryExpr.getChild(0);
        JmmNode right = binaryExpr.getChild(1);

        Kind lKind = Kind.fromString(left.getKind());
        Kind rKind = Kind.fromString(right.getKind());

        if (lKind == Kind.INTEGER_LITERAL && rKind == Kind.INTEGER_LITERAL) {
            int lVal = Integer.parseInt(left.get("value"));
            int rVal = Integer.parseInt(right.get("value"));

            if (op.equals("<")) {
                boolean result = lVal < rVal;
                binaryExpr.replace(Helper.generateNewBoolLiteral(result));
                return true;
            }

            int computed;
            if (op.equals("+")) {
                computed = lVal + rVal;
            } else if (op.equals("-")) {
                computed = lVal - rVal;
            } else if (op.equals("*")) {
                computed = lVal * rVal;
            } else if (op.equals("/")) {
                computed = lVal / rVal;
            } else {
                throw new IllegalStateException("Invalid integer operator: " + op);
            }

            binaryExpr.removeChild(left);
            binaryExpr.removeChild(right);
            binaryExpr.replace(Helper.generateNewIntLiteral(computed));
            return true;

        } else if (lKind == Kind.BOOLEAN_LITERAL && rKind == Kind.BOOLEAN_LITERAL) {
            boolean lBool = left.get("value").equals("true");
            boolean rBool = right.get("value").equals("true");

            if (!"&&".equals(op)) {
                throw new IllegalStateException("Invalid boolean operator: " + op);
            }

            binaryExpr.replace(Helper.generateNewBoolLiteral(lBool && rBool));
            return true;
        }

        return false;
    }
}
