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

    //public static Type unkown() { }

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

    //converts a node with kind = "type" (name off the rule in grammar)  into an instance of table.type
    public static Type convertType(JmmNode typeNode) {

        String name = typeNode.get("name"); // Get the type name (e.g., "int", "boolean")
        boolean isArray = Boolean.parseBoolean(typeNode.getOptional("isArray").orElse("false")); // Check if it's an array
        boolean isVariadic = Boolean.parseBoolean(typeNode.getOptional("isVariadic").orElse("false")); // Check if it's an array

        Type temp = new Type(name, isArray);
        temp.putObject("isVariadic",isVariadic);
        return temp;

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



}
