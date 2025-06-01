package pt.up.fe.comp2025.ast;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.symboltable.JmmSymbolTable;

import java.util.List;

/**
 * Utility methods regarding types.
 */

//update functions to support more types (other then "init")
public class TypeUtils {

    private final JmmSymbolTable table;
    private String currentMethod;
    //imports

    public TypeUtils(SymbolTable table) {
        this.table = (JmmSymbolTable) table;
    }

    public void setCurrentMethod(String currentMethod) {
        this.currentMethod = currentMethod;
    }

    public String getCurrentMethod() {
        return this.currentMethod;
    }
    //public static Type unkown() { }

    public static Type newIntType() {
        Type t = new Type("int", false);
        t.putObject("isImported", false);
        return t;
    }

    public  Type newClassType() {
        Type t = new Type(table.getClassName(), false);
        t.putObject("isImported", table.isClassImported());
        return t;
    }

    public static Type newBoolType() {
        Type t =  new Type("boolean", false);
        t.putObject("isImported", false);
        return t;
    }

    public static Type newArrayType(String varType) {
        Type t = new Type(varType, true);
        t.putObject("isImported", false);
        return t;
    }

    public static Type newCustomType(String varType, boolean isArray,boolean isImported) {
        Type t = new Type(varType, isArray);
        t.putObject("isImported", isImported);
        return t;
    }

    public Type newReturnVoidType() {
        Type t = new Type("void", false);
        t.putObject("isImported", false);
        return t;
    }

    //converts a node with kind = "type" (name off the rule in grammar)  into an instance of table.type
    public  Type convertType(JmmNode typeNode) {

        List<String> packages = table.getImports();
        String classSuper = table.getSuper();
        String className = table.getClassName();

        String name = typeNode.get("name");
        boolean isArray = Boolean.parseBoolean(typeNode.getOptional("isArray").orElse("false"));
        boolean isVariadic = Boolean.parseBoolean(typeNode.getOptional("isVariadic").orElse("false"));


        boolean isImported = className.equals(name) && classSuper != null
                ? packages.contains(classSuper)
                : packages.contains(name);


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
    public  Type getExprType(JmmNode expr){
        if(expr.hasAttribute("exprType")){
            return expr.getObject("exprType",Type.class);
        }
        Type type = convertExprType(expr);
        expr.putObject("exprType", type);
        return type;
    }


    //Change name to calcutaleExprType
    private Type convertExprType(JmmNode expr) {
        switch (Kind.fromString(expr.getKind())){
            case INTEGER_LITERAL:
                return newIntType();

            case BOOLEAN_LITERAL:
                return newBoolType();

            case VAR_REF_EXPR:
                return table.findVariable(expr.get("name"), this.currentMethod);

            case ARRAY_EXPR:
                Type temp = getExprType(expr.getChild(0));
                return newArrayType(temp.getName());

            case NEW_ARRAY_EXPR:
                //array Type
                return newArrayType("int");

            case ARRAY_ACCESS_EXPR:

                Type arrayType = getExprType(expr.getChild(0));
                return newCustomType(arrayType.getName(),false, (boolean) arrayType.getObject("isImported"));



            case NEW_OBJECT_EXPR:

                if(table.getImports().contains(expr.get("name"))){
                    Type t = new Type(expr.get("name"),false);
                    t.putObject("isImported",true);
                    return t;
                }
                if(table.getClassName().equals(expr.get("name"))){
                    Type t = new Type(expr.get("name"),false);
                    t.putObject("isImported",table.isClassImported());
                    return t;
                }
                return null;

            case CALL_EXPR:
                Type classType = Kind.fromString(expr.getChild(0).getKind()) == Kind.THIS_EXPR
                        ? newClassType()
                        : getExprType(expr.getChild(0));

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
                return getExprType(expr.getChild(0));
            case IF_STMT:
                Type cond = getExprType(expr.getChild(0));
                if (!"boolean".equals(cond.getName()))
                    throw new RuntimeException("If condition is not boolean: " + cond.getName());
                return newBoolType();

            case WHILE_STMT:
                Type whileCond = getExprType(expr.getChild(0));
                if (!"boolean".equals(whileCond.getName()))
                    throw new RuntimeException("While condition is not boolean: " + whileCond.getName());
                return newBoolType();

            case THIS_EXPR:
                return getExprType(expr.getParent());
            case MEMBER_ACCESS_EXPR:
                return  newIntType();            case BINARY_EXPR:
                if ("*+-/".contains(expr.get("op"))) {
                    return newIntType();
                }
                else if ("<><=>=".contains(expr.get("op"))) {
                    return newBoolType(); 
                }
                else return newBoolType();
        }
       
        Type t = new Type("error",false);
        t.putObject("isImported",false);
        return t;

    }

    public Boolean isJustField(String varName) {
        return table.isJustField(currentMethod, varName);
    }

}
