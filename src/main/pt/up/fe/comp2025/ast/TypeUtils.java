package pt.up.fe.comp2025.ast;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.symboltable.JmmSymbolTable;

/**
 * Utility methods regarding types.
 */
public class TypeUtils {


    private final JmmSymbolTable table;

    public TypeUtils(SymbolTable table) {
        this.table = (JmmSymbolTable) table;
    }

    public static Type newIntType() {
        return new Type("int", false);
    }

    public static Type newBoolType() {
        return new Type("boolean", false);
    }

    public static Type newStringType() {
        return new Type("string", false);
    }

    public static Type newMethodType() {
        return new Type("method", false);
    }

    public static Type newImportType() {
        return new Type("import", false);
    }

    public static Type convertType(JmmNode typeNode) {

        // TODO: When you support new types, this must be updated
        var name = typeNode.get("name");
        var isArray = false;

        return new Type(name, isArray);
    }


    /**
     * Gets the {@link Type} of an arbitrary expression.
     *
     * @param expr
     * @return
     */
    public Type getExprType(JmmNode expr) {

        // TODO: Update when there are new types
        return new Type("int", false);
    }

    public static Type getReturnType(JmmNode retExpr, SymbolTable table) {
        JmmNode curr = retExpr;

        while (curr != null) {
            if (Kind.METHOD_DECL.toString().equals(curr.getKind())){
                String methodName = curr.get("name");
                if ("main".equals(methodName)) {
                    return new Type("void", false);
                }
                JmmNode type = curr.getChild(0);
                String typeKind = type.getKind().toString();

                switch (typeKind) {
                    case "BoolType":
                        return newBoolType();
                    case "StringType":
                        return newStringType();
                    case "CustomType":
                        return new Type(type.get("val"), false);
                    default:
                        return newIntType();
                }
            }
            curr = curr.getParent();
        }
        return null;
    }

}
