package pt.up.fe.comp2025.ast;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.symboltable.JmmSymbolTable;

import javax.lang.model.element.TypeElement;
import java.nio.file.FileAlreadyExistsException;
import java.util.List;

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
        Type t = new Type("int", false);
        t.putObject("isImported", false);
        return t;
    }

    public static Type newBoolType() {
        Type t =  new Type("boolean", false);
        t.putObject("isImported", false);
        return t;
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

    public static Type newArrayType() {
        Type t = new Type("int", true);
        t.putObject("isImported", false);
        return t;
    }

    //converts a node with kind = "type" (name off the rule in grammar)  into an instance of table.type
    public static Type convertType(JmmNode typeNode) {

        String name = typeNode.get("name"); // Get the type name (e.g., "int", "boolean")
        boolean isArray = Boolean.parseBoolean(typeNode.getOptional("isArray").orElse("false")); // Check if it's an array
        boolean isVariadic = Boolean.parseBoolean(typeNode.getOptional("isVariadic").orElse("false")); // Check if it's an variadic

        Type temp = new Type(name, isArray);
        temp.putObject("isVariadic",isVariadic);
        temp.putObject("isImported", false);
        return temp;

    }
    public static Type convertType(JmmNode typeNode, List<String> imports) {
        String name = typeNode.get("name");
        boolean isArray = Boolean.parseBoolean(typeNode.getOptional("isArray").orElse("false"));
        boolean isVariadic = Boolean.parseBoolean(typeNode.getOptional("isVariadic").orElse("false"));
        boolean isImported = imports.contains("[" + name + "]");

        Type type = new Type(name, isArray);
        type.putObject("isVariadic", isVariadic);
        type.putObject("isImported", isImported);
        return type;
    }


    /**
     * Gets the {@link Type} of an arbitrary expression.
     *
     * @param expr
     * @return
     */

    //or lazyloading (optional)
    public Type getExprType(JmmNode expr) {


        return new Type("int", false);
    }


    public Type getExprType(JmmNode expr, String method) {
        if (expr.hasAttribute("exprType")){
            return expr.getObject("exprType", Type.class);
        }
        switch (Kind.fromString(expr.getKind())){
            case INTEGER_LITERAL:
                return newIntType();
            case BOOLEAN_LITERAL:
                return newBoolType();
            case VAR_REF_EXPR:
                return table.findVariable(expr.get("name"), method);
            case ARRAY_EXPR:
                Type temp = getExprType(expr.getChild(0), method);
                Type array =   new Type(temp.getName(), true);
                array.putObject("isImported",false);
                return array;
            case NEW_ARRAY_EXPR:
                Type arrayType = newArrayType();
                return arrayType;
            case ARRAY_ACCESS_EXPR:
                Type access = getExprType(expr.getChild(0), method);
                Type finalVal = new Type(access.getName(), false);
                finalVal.putObject("isImported",false);
                return finalVal;
            case NEW_OBJECT_EXPR:
                if(table.getImports().contains("["+expr.get("name")+"]")){
                    Type t = new Type(expr.get("name"),false);
                    t.putObject("isImported",true);
                    return t;
                }
                if(table.getClassName().equals("["+expr.get("name")+"]")){
                    Type t = new Type(expr.get("name"),false);
                    t.putObject("isImported",false);
                    return t;
                }
                return null;
            case CALL_EXPR:
                Type classType = getExprType(expr.getChild(0), method);
                if (classType.getName().equals(table.getClassName())) {
                    Type t = table.getReturnType(expr.get("name"));
                    t.putObject("isImported", false);
                    return t;
                }
                if (Boolean.TRUE.equals(classType.getObject("isImported"))) {
                    Type t = new Type(expr.get("name"), false);
                    t.putObject("isImported", true);
                    return t;
                }
                return null;
            case GROUPING:
                return getExprType(expr.getChild(0), method);
            case IF_STMT:
                Type cond = getExprType(expr.getChild(0), method);
                if (!"boolean".equals(cond.getName()))
                    throw new RuntimeException("If condition is not boolean: " + cond.getName());
                return newBoolType();
            case IF_CLAUSE:
                return getExprType(expr.getChild(0),method);
            case WHILE_STMT:
                Type whileCond = getExprType(expr.getChild(0), method);
                if (!"boolean".equals(whileCond.getName()))
                    throw new RuntimeException("While condition is not boolean: " + whileCond.getName());
                return newBoolType();
            case BINARY_EXPR:
                String op = expr.get("op");
                // Operações aritméticas retornam int
                if ("+-*/".contains(op)) {
                    return newIntType();
                }
                // Operações de comparação retornam boolean
                else if ("<><=>=".contains(op) || "==".equals(op) || "!=".equals(op)) {
                    return newBoolType();
                }
                // Operações lógicas retornam boolean
                else if ("&&".equals(op) || "||".equals(op)) {
                    return newBoolType();
                }
                // Caso padrão (desconhecido)
                return newIntType();
        }
        Type t = new Type("error",false);
        t.putObject("isImported",false);
        expr.putObject("exprType", t);
        return t;
    }

    /**
     * Sets method name attribute in JmmNode.
     *
     * @param node
     * @param methodName
     */
    public static void setMethodName(JmmNode node, String methodName) {
        node.putObject("methodName", methodName);
    }

    /**
     * Gets method name from JmmNode attribute.
     *
     * @param node
     * @return
     */
    public static String getMethodName(JmmNode node) {
        // If the method name was already set, return it
        if (node.hasAttribute("methodName")) {
            return node.get("methodName");
        }
        
        // Otherwise, return the name attribute
        return node.get("name");
    }

}
