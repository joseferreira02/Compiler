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
                // Verificar se o tipo é realmente um array
                if (!arrayType.isArray()) {
                    Type errorType = new Type("error", false);
                    errorType.putObject("isImported", false);
                    errorType.putObject("errorMessage", "Cannot access non-array type as array");
                    return errorType;
                }
                
                // Verificar se o índice é um inteiro
                Type indexType = getExprType(expr.getChild(1));
                if (!"int".equals(indexType.getName())) {
                    Type errorType = new Type("error", false);
                    errorType.putObject("isImported", false);
                    errorType.putObject("errorMessage", "Array index must be an integer");
                    return errorType;
                }
                
                return newCustomType(arrayType.getName(), false, (boolean) arrayType.getObject("isImported"));

            case NEW_OBJECT_EXPR:
                if(table.getImports().contains(expr.get("name"))){
                    Type t = new Type(expr.get("name"), false);
                    t.putObject("isImported", true);
                    return t;
                }
                if(table.getClassName().equals(expr.get("name"))){
                    Type t = new Type(expr.get("name"), false);
                    t.putObject("isImported", table.isClassImported());
                    return t;
                }
                
                // Se não é uma classe importada nem a própria classe, é um erro
                Type errorType = new Type("error", false);
                errorType.putObject("isImported", false);
                errorType.putObject("errorMessage", "Class " + expr.get("name") + " is not imported or defined");
                return errorType;

            case CALL_EXPR:
                Type classType = Kind.fromString(expr.getChild(0).getKind()) == Kind.THIS_EXPR
                        ? newClassType()
                        : getExprType(expr.getChild(0));

                if (classType.getName().equals(table.getClassName())) {
                    Type t = table.getReturnType(expr.get("name"));
                    if (t == null) {
                        Type methodErrorType = new Type("error", false);
                        methodErrorType.putObject("isImported", false);
                        methodErrorType.putObject("errorMessage", "Method " + expr.get("name") + " not found in class");
                        return methodErrorType;
                    }
                    t.putObject("isImported", false);
                    return t;
                }
                if (Boolean.TRUE.equals(classType.getObject("isImported"))) {
                    Type t = new Type(expr.get("name"), false);
                    t.putObject("isImported", true);
                    return t;
                }
                
                
                Type methodErrorType = new Type("error", false);
                methodErrorType.putObject("isImported", false);
                methodErrorType.putObject("errorMessage", "Method not found or class type unknown");
                return methodErrorType;

            case GROUPING:
                return getExprType(expr.getChild(0));
                
            case IF_STMT:
                Type cond = getExprType(expr.getChild(0));
                if (!"boolean".equals(cond.getName())) {
                    Type condErrorType = new Type("error", false);
                    condErrorType.putObject("isImported", false);
                    condErrorType.putObject("errorMessage", "If condition must be boolean");
                    return condErrorType;
                }
                return newBoolType();

            case WHILE_STMT:
                Type whileCond = getExprType(expr.getChild(0));
                if (!"boolean".equals(whileCond.getName())) {
                    Type whileErrorType = new Type("error", false);
                    whileErrorType.putObject("isImported", false);
                    whileErrorType.putObject("errorMessage", "While condition must be boolean");
                    return whileErrorType;
                }
                return newBoolType();

            case THIS_EXPR:
                return newClassType();
                
            case MEMBER_ACCESS_EXPR:
                // Verificando especificamente acesso a length de arrays
                if (expr.get("name").equals("length")) {
                    Type objectType = getExprType(expr.getChild(0));
                    if (objectType.isArray()) {
                        return newIntType(); 
                    } else {
                        Type memberErrorType = new Type("error", false);
                        memberErrorType.putObject("isImported", false);
                        memberErrorType.putObject("errorMessage", "Cannot access length on non-array type");
                        return memberErrorType;
                    }
                }
                return newIntType();
                
            case BINARY_EXPR:
                String op = expr.get("op");
                Type leftType = getExprType(expr.getChild(0));
                Type rightType = getExprType(expr.getChild(1));
                
                
                if ("*+-/%".contains(op)) {
                    if ("int".equals(leftType.getName()) && "int".equals(rightType.getName())) {
                        return newIntType();
                    } else {
                        Type opErrorType = new Type("error", false);
                        opErrorType.putObject("isImported", false);
                        opErrorType.putObject("errorMessage", "Arithmetic operations require integer operands");
                        return opErrorType;
                    }
                }
                
                else if ("<><=>=".contains(op)) {
                    if ("int".equals(leftType.getName()) && "int".equals(rightType.getName())) {
                        return newBoolType();
                    } else {
                        Type opErrorType = new Type("error", false);
                        opErrorType.putObject("isImported", false);
                        opErrorType.putObject("errorMessage", "Relational operations require integer operands");
                        return opErrorType;
                    }
                }
                
                else if ("&&||".contains(op)) {
                    if ("boolean".equals(leftType.getName()) && "boolean".equals(rightType.getName())) {
                        return newBoolType();
                    } else {
                        Type opErrorType = new Type("error", false);
                        opErrorType.putObject("isImported", false);
                        opErrorType.putObject("errorMessage", "Logical operations require boolean operands");
                        return opErrorType;
                    }
                }
                
                else if ("==".equals(op) || "!=".equals(op)) {
                    if (typesAreCompatible(leftType, rightType)) {
                        return newBoolType();
                    } else {
                        Type opErrorType = new Type("error", false);
                        opErrorType.putObject("isImported", false);
                        opErrorType.putObject("errorMessage", "Cannot compare incompatible types");
                        return opErrorType;
                    }
                }
                
                return newBoolType();
        }
       
        Type t = new Type("error", false);
        t.putObject("isImported", false);
        t.putObject("errorMessage", "Unknown expression type");
        return t;
    }
    
    // Método auxiliar para verificar se dois tipos são compatíveis para comparação
    private boolean typesAreCompatible(Type type1, Type type2) {
        
        if (type1.getName().equals(type2.getName()) && type1.isArray() == type2.isArray()) {
            return true;
        }
        
        
        if (!type1.isArray() && !type2.isArray()) {
            
            if (type1.getName().equals(table.getClassName()) && type2.getName().equals(table.getSuper()) ||
                type2.getName().equals(table.getClassName()) && type1.getName().equals(table.getSuper())) {
                return true;
            }
        }
        
        return false;
    }

    public Boolean isJustField(String varName) {
        return table.isJustField(currentMethod, varName);
    }

}
