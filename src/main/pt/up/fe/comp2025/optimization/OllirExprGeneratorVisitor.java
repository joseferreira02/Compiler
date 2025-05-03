package pt.up.fe.comp2025.optimization;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.ast.PreorderJmmVisitor;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.comp2025.symboltable.JmmSymbolTable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static pt.up.fe.comp2025.ast.Kind.*;

/**
 * Generates OLLIR code from JmmNodes that are expressions.
 */
public class OllirExprGeneratorVisitor extends PreorderJmmVisitor<Void, OllirExprResult> {

    private static final String SPACE = " ";
    private static final String ASSIGN = ":=";
    private final String END_STMT = ";\n";

    private final SymbolTable table;

    private final TypeUtils types;
    private final OptUtils ollirTypes;


    public OllirExprGeneratorVisitor(SymbolTable table) {
        this.table = table;
        this.types = new TypeUtils(table);
        this.ollirTypes = new OptUtils(types);
    }


    @Override
    protected void buildVisitor() {
        addVisit(VAR_REF_EXPR, this::visitVarRef);
        addVisit(BINARY_EXPR, this::visitBinExpr);
        addVisit(INTEGER_LITERAL, this::visitInteger);
        addVisit(BOOLEAN_LITERAL, this::visitBoolean);
        addVisit(CALL_EXPR, this::visitMethodCallExpr);
        addVisit(NEW_ARRAY_EXPR, this::visitNewArrayExpr);
        addVisit(ARRAY_ACCESS_EXPR, this::visitArrayAccessExpr);
        // Removing undefined constants
        // addVisit(RELATIONAL_EXPR, this::visitRelationalExpr);
        // addVisit(LOGICAL_EXPR, this::visitLogicalExpr);
        // addVisit(LENGTH_EXPR, this::visitLengthExpr);
        addVisit(NEW_OBJECT_EXPR, this::visitNewObjectExpr);

        setDefaultVisit(this::defaultVisit);
    }

    private OllirExprResult visitInteger(JmmNode node, Void unused) {
        var intType = TypeUtils.newIntType();
        String ollirIntType = ollirTypes.toOllirType(intType);
        String code = node.get("value") + ollirIntType;
        return new OllirExprResult(code);
    }

    private OllirExprResult visitBoolean(JmmNode node, Void unused) {
        var boolType = TypeUtils.newBoolType();
        String ollirBoolType = ollirTypes.toOllirType(boolType);
        String value = node.get("value").equals("true") ? "1" : "0";
        return new OllirExprResult(value + ollirBoolType);
    }

    private OllirExprResult visitString(JmmNode node, Void unused) {
        var stringType = TypeUtils.newStringType();
        String ollirStringType = ollirTypes.toOllirType(stringType);
        String code = node.get("value") + ollirStringType;
        return new OllirExprResult(code);
    }

    private OllirExprResult visitBinExpr(JmmNode node, Void unused) {
        var lhs = visit(node.getChild(0));
        var rhs = visit(node.getChild(1));

        StringBuilder computation = new StringBuilder();

        // code to compute the children
        computation.append(lhs.getComputation());
        computation.append(rhs.getComputation());

        // code to compute self
        Type resType = types.getExprType(node);
        String resOllirType = ollirTypes.toOllirType(resType);
        String code = ollirTypes.nextTemp() + resOllirType;

        computation.append(code).append(SPACE)
                .append(ASSIGN).append(resOllirType).append(SPACE)
                .append(lhs.getCode()).append(SPACE);

        // Map operator to OLLIR format
        String operator = mapOperator(node.get("op"));
        computation.append(operator).append(ollirTypes.toOllirType(resType)).append(SPACE)
                .append(rhs.getCode()).append(END_STMT);

        return new OllirExprResult(code, computation);
    }

    /**
     * Maps Java operators to their OLLIR representations
     */
    private String mapOperator(String op) {
        return switch (op) {
            case "+" -> "+";
            case "-" -> "-";
            case "" -> "";
            case "/" -> "/";
            case "&&" -> "&&";
            case "||" -> "||";
            case "<" -> "<";
            case ">" -> ">";
            case ">=" -> ">=";
            case "<=" -> "<=";
            case "==" -> "==";
            case "!=" -> "!=";
            default -> op;
        };
    }

    private OllirExprResult visitVarRef(JmmNode node, Void unused) {

        var id = node.get("name");
        Type type = types.getExprType(node);
        String ollirType = ollirTypes.toOllirType(type);

        String code = id + ollirType;

        return new OllirExprResult(code);
    }

    /**
     * Handles method call expressions: obj.method(args)
     */
    private OllirExprResult visitCallExpr(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        // Process the target object
        JmmNode targetNode = node.getChild(0);
        OllirExprResult target = visit(targetNode);
        computation.append(target.getComputation());

        String methodName = node.get("name");

        // Process method arguments
        List<OllirExprResult> args = new ArrayList<>();
        for (int i = 1; i < node.getNumChildren(); i++) {
            OllirExprResult arg = visit(node.getChild(i));
            computation.append(arg.getComputation());
            args.add(arg);
        }

        // Determine method return type
        Type returnType = types.getExprType(node);
        String ollirReturnType = ollirTypes.toOllirType(returnType);

        // Create temporary variable to hold the result
        String tempVar = ollirTypes.nextTemp();
        String code = tempVar + ollirReturnType;

        // Build argument list
        String argsStr = args.stream()
                .map(OllirExprResult::getCode)
                .collect(Collectors.joining(", "));

        // Determine the correct invocation type
        String invokeType;
        String targetCode = target.getCode();

        if (targetCode.toLowerCase().matches("^[a-z]+\\.[a-z].*")) {
            // If target appears to be a static reference (like io.println)
            invokeType = "invokestatic";
        } else if (targetCode.equals("this")) {
            // Method called on this object
            invokeType = "invokevirtual";
        } else if (isImportedStatic(targetCode)) {
            // Static method on an imported class
            invokeType = "invokestatic";
        } else {
            // Default to virtual call (instance method)
            invokeType = "invokevirtual";
        }

        // Generate the method call
        computation.append(code).append(SPACE)
                .append(ASSIGN).append(ollirReturnType).append(SPACE)
                .append(invokeType).append("(")
                .append(target.getCode()).append(", \"")
                .append(methodName).append("\"");

        // Add arguments if any
        if (!args.isEmpty()) {
            computation.append(", ").append(argsStr);
        }

        computation.append(")").append(ollirReturnType)
                .append(END_STMT);

        return new OllirExprResult(code, computation);
    }

    /**
     * Checks if the given identifier refers to an imported static method
     */
    private boolean isImportedStatic(String id) {
        for (String importName : table.getImports()) {
            if (importName.contains(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handles array creation expressions: new int[size]
     */
    private OllirExprResult visitNewArrayExpr(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        // Get the array type
        Type elementType = TypeUtils.newIntType();  // Arrays in JMM are always int arrays
        String ollirArrayType = ".array" + ollirTypes.toOllirType(elementType);

        // Create a temporary variable to hold the new array
        String tempVar = ollirTypes.nextTemp();
        String code = tempVar + ollirArrayType;

        // Process the size expression if it exists
        if (node.getNumChildren() > 0) {
            JmmNode sizeNode = node.getChild(0);
            OllirExprResult sizeExpr = visit(sizeNode);
            computation.append(sizeExpr.getComputation());

            // Generate the array creation with size
            computation.append(code).append(SPACE)
                    .append(ASSIGN).append(ollirArrayType).append(SPACE)
                    .append("new(array, ").append(sizeExpr.getCode()).append(")")
                    .append(ollirArrayType)
                    .append(END_STMT);
        } else {
            // Generate the array creation with default size 10 if no size is provided
            computation.append(code).append(SPACE)
                    .append(ASSIGN).append(ollirArrayType).append(SPACE)
                    .append("new(array, 10").append(".i32)")
                    .append(ollirArrayType)
                    .append(END_STMT);
        }

        return new OllirExprResult(code, computation);
    }

    /**
     * Handles array access expressions: array[index]
     */
    private OllirExprResult visitArrayAccessExpr(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        // Process the array and index expressions
        JmmNode arrayNode = node.getChild(0);
        JmmNode indexNode = node.getChild(1);

        OllirExprResult arrayExpr = visit(arrayNode);
        OllirExprResult indexExpr = visit(indexNode);

        computation.append(arrayExpr.getComputation());
        computation.append(indexExpr.getComputation());

        // Determine the element type (should be the base type of the array)
        Type elementType = types.getExprType(node);
        String ollirElementType = ollirTypes.toOllirType(elementType);

        // Create a temporary variable for the result
        String tempVar = ollirTypes.nextTemp();
        String code = tempVar + ollirElementType;

        // Generate the array access code
        computation.append(code).append(SPACE)
                .append(ASSIGN).append(ollirElementType).append(SPACE)
                .append(arrayExpr.getCode()).append("[")
                .append(indexExpr.getCode()).append("]")
                .append(ollirElementType)
                .append(END_STMT);

        return new OllirExprResult(code, computation);
    }

    /**
     * Lida com expressões de obtenção do comprimento de um array: array.length
     */
    private OllirExprResult visitArrayLength(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        // Processa a expressão do array
        JmmNode arrayNode = node.getChild(0);
        OllirExprResult arrayResult = visit(arrayNode);
        computation.append(arrayResult.getComputation());

        // O tipo de retorno da operação length é sempre um inteiro
        Type intType = TypeUtils.newIntType();
        String ollirIntType = ollirTypes.toOllirType(intType);

        // Cria uma variável temporária para armazenar o resultado
        String tempVar = ollirTypes.nextTemp();
        String code = tempVar + ollirIntType;

        // Gera o código para a operação de comprimento do array
        computation.append(code).append(SPACE)
                .append(ASSIGN).append(ollirIntType).append(SPACE)
                .append("arraylength(").append(arrayResult.getCode()).append(")")
                .append(ollirIntType).append(END_STMT);

        return new OllirExprResult(code, computation);
    }

    /**
     * Checks if the given code refers to an imported class
     */
    private boolean isImportedClass(String code) {
        // Check against the list of imports from the symbol table
        for (String importName : table.getImports()) {
            // Remove brackets from import name (e.g., "[io]" -> "io")
            String cleanImportName = importName.replaceAll("[\\[\\]]", "");
            if (code.equals(cleanImportName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Default visitor. Visits every child node and return an empty result.
     *
     * @param node
     * @param unused
     * @return
     */
    private OllirExprResult defaultVisit(JmmNode node, Void unused) {

        for (var child : node.getChildren()) {
            visit(child);
        }

        return OllirExprResult.EMPTY;
    }

    private OllirExprResult visitMethodCallExpr(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        JmmNode targetNode = node.getChild(0);
        // Use the attribute "name" instead of "methodName" since CALL_EXPR uses "name"
        String methodName = node.hasAttribute("methodName") ? node.get("methodName") : node.get("name");

        OllirExprResult target = visit(targetNode);
        computation.append(target.getComputation());

        String targetCode = target.getCode();

        // Check if this is a static call (io, System, imported classes, etc.)
        boolean isStatic = isStaticCall(targetNode);

        // Determine appropriate call type
        String callPrefix = isStatic ? "invokestatic" : "invokevirtual";

        List<String> argsCode = new ArrayList<>();
        for (int i = 1; i < node.getChildren().size(); i++) {
            JmmNode argNode = node.getChild(i);

            // Handle complex array access with method call index
            if (argNode.getKind().equals("ArrayAccessExpr") &&
                    argNode.getChild(1).getKind().equals("CallExpr")) {

                // 1. Evaluate the index (method call)
                OllirExprResult index = visit(argNode.getChild(1));
                computation.append(index.getComputation());

                String tempIndex = ollirTypes.nextTemp() + ".i32";
                computation.append(tempIndex).append(" :=.i32 ")
                        .append(index.getCode()).append(END_STMT);

                // 2. Evaluate the array
                String arrayName = argNode.getChild(0).get("name");
                String tempArrayAccess = ollirTypes.nextTemp() + ".i32";
                computation.append("   ").append(tempArrayAccess).append(" :=.i32 ")
                        .append(arrayName).append(".array.i32[").append(tempIndex).append("].i32")
                        .append(END_STMT);

                argsCode.add(tempArrayAccess);

            } else {
                OllirExprResult arg = visit(argNode);
                computation.append(arg.getComputation());
                argsCode.add(arg.getCode());
            }
        }

        // Use the types instance variable to call getExprType
        Type returnType = types.getExprType(node);
        String ollirRetType = ollirTypes.toOllirType(returnType);

        String args = argsCode.isEmpty() ? "" : ", " + String.join(", ", argsCode);
        String code = String.format("%s(%s, \"%s\"%s)%s", callPrefix, targetCode, methodName, args, ollirRetType);

        return new OllirExprResult(code, computation);
    }


    // Verifica se é chamada estática
    private boolean isStaticCall(JmmNode targetNode) {
        // Check if it's a VarRefExpr referencing known static classes like io
        if (targetNode.getKind().equals("VarRefExpr")) {
            String targetName = targetNode.get("name");
            // These are known classes with static methods
            return targetName.equals("io") ||
                    targetName.equals("System") ||
                    targetName.equals("MathUtils") ||
                    targetName.equals("ioPlus") ||
                    table.getImports().contains(targetName);
        }
        return false;
    }

    /**
     * Handles new object expressions: new ClassName()
     */
    private OllirExprResult visitNewObjectExpr(JmmNode node, Void unused) {
        StringBuilder computation = new StringBuilder();

        // Get the type of the new object using the types instance
        Type type = types.getExprType(node);
        String className = type.getName();
        String ollirType = ollirTypes.toOllirType(type);

        // Create a temporary variable to hold the result
        String tempVar = ollirTypes.nextTemp();
        String code = tempVar + ollirType;

        // Generate the object creation code
        computation.append(code).append(SPACE)
                .append(ASSIGN).append(ollirType).append(SPACE)
                .append("new(").append(className).append(")")
                .append(ollirType).append(END_STMT);

        // Add constructor call
        computation.append("invokespecial(")
                .append(tempVar).append(ollirType)
                .append(", \"<init>\").V")
                .append(END_STMT);

        return new OllirExprResult(code, computation);
    }
}