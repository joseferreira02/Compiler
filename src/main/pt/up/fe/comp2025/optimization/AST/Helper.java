package pt.up.fe.comp2025.optimization.AST;

import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.ast.JmmNodeImpl;
import pt.up.fe.comp2025.ast.Kind;

import java.util.Collections;

public class Helper {
    public static JmmNode generateNewIntLiteral(int value) {
        JmmNode res = new JmmNodeImpl(Collections.singletonList(Kind.INTEGER_LITERAL.toString()));
        res.put("value", String.valueOf(value));
        return res;
    }
    public static JmmNode generateNewBoolLiteral(boolean value) {
        JmmNode res = new JmmNodeImpl(Collections.singletonList(Kind.BOOLEAN_LITERAL.toString()));
        res.put("value", value ? "true" : "false");
        return res;
    }
}
