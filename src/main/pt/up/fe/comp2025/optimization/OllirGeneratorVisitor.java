package pt.up.fe.comp2025.optimization;

import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.AJmmVisitor;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;

import java.util.List;
import java.util.stream.Collectors;

import static pt.up.fe.comp2025.ast.Kind.*;

/**
 * Generates OLLIR code from JmmNodes that are not expressions.
 */
public class OllirGeneratorVisitor extends AJmmVisitor<Void, String> {

    private static final String SPACE = " ";
    private static final String ASSIGN = ":=";
    private final String END_STMT = ";\n";
    private final String NL = "\n";
    private final String L_BRACKET = " {\n";
    private final String R_BRACKET = "}\n";


    private final SymbolTable table;

    private final TypeUtils types;
    private final OptUtils ollirTypes;


    private final OllirExprGeneratorVisitor exprVisitor;

    public OllirGeneratorVisitor(SymbolTable table) {
        this.table = table;
        this.types = new TypeUtils(table);
        this.ollirTypes = new OptUtils(types);
        exprVisitor = new OllirExprGeneratorVisitor(table);
    }


    @Override
    protected void buildVisitor() {

        addVisit(PROGRAM, this::visitProgram);
        addVisit(IMPORT_DECL, this::visitImport);
        addVisit(CLASS_DECL, this::visitClass);
        addVisit(METHOD_DECL, this::visitMethodDecl);
        addVisit(PARAM, this::visitParam);
        addVisit(RETURN_STMT, this::visitReturn);
        addVisit(ASSIGN_STMT, this::visitAssignStmt);
        addVisit(EXPR_STMT, this::visitExprStmt);
        addVisit(IF_STMT, this::visitIfStmt);
        addVisit(WHILE_STMT, this::visitWhileStmt);
        addVisit(VAR_DECL, this::visitVarDecl);
        addVisit(SCOPE_STMT, this::visitScopeStmt);

        setDefaultVisit(this::defaultVisit);
    }

    private String visitScopeStmt(JmmNode node, Void unused) {

        StringBuilder code = new StringBuilder();
        for (var child : node.getChildren()) {
            code.append(visit(child));
        }
        return code.toString();
    }


    // Contador para rótulos únicos
    private int labelCounter = 0;
    
    private String newLabel(String prefix) {
        return prefix + (labelCounter++);
    }
    
    private String visitIfStmt(JmmNode node, Void unused) {
        StringBuilder code = new StringBuilder();
        
        // Obtém a expressão de condição
        JmmNode conditionNode = node.getChild(0);
        var condResult = exprVisitor.visit(conditionNode);
        code.append(condResult.getComputation());
        
        // Cria rótulos únicos para os blocos then, else e end
        String elseLabel = newLabel("else_");
        String endLabel = newLabel("endif_");
        
        // Se a condição for falsa, pula para o bloco else
        if (condResult.getCode() != null && !condResult.getCode().isEmpty()) {
            code.append("if (").append(condResult.getCode()).append(" ==.bool 0.bool) goto ")
                    .append(elseLabel).append(END_STMT);
        } else {
            // Fallback para condições faltando
            code.append("if (0.bool ==.bool 0.bool) goto ")
                    .append(elseLabel).append(END_STMT);
        }

        // Bloco THEN (parte verdadeira)
        if (node.getNumChildren() > 1) {
            JmmNode thenNode = node.getChild(1);
            code.append(visit(thenNode));
        }
        
        // Pula o bloco else ao final do bloco then
        code.append("goto ").append(endLabel).append(END_STMT);
        
        // Rótulo ELSE
        code.append(elseLabel).append(":" + NL);
        
        // Bloco ELSE (parte falsa)
        if (node.getNumChildren() > 2) {
            JmmNode elseNode = node.getChild(2);
            code.append(visit(elseNode));
        }
        
        // Rótulo END
        code.append(endLabel).append(":" + NL);
        
        return code.toString();
    }

    private String visitWhileStmt(JmmNode node, Void unused) {
        StringBuilder code = new StringBuilder();
        
        // Cria rótulos para o loop
        String condLabel = newLabel("loop_cond_");
        String endLabel = newLabel("loop_end_");
        
        // Rótulo para a condição do loop
        code.append(condLabel).append(":" + NL);
        
        // Obtém a expressão de condição
        JmmNode conditionNode = node.getChild(0);
        var condResult = exprVisitor.visit(conditionNode);
        code.append(condResult.getComputation());
        
        // Se condição == false, sair do loop
        code.append("if (").append(condResult.getCode()).append(" ==.bool 0.bool) goto ").append(endLabel).append(END_STMT);
        
        // Corpo do loop
        if (node.getNumChildren() > 1) {
            JmmNode bodyNode = node.getChild(1);
            code.append(visit(bodyNode));
        }
        
        // Voltar para verificar a condição novamente
        code.append("goto ").append(condLabel).append(END_STMT);
        
        // Rótulo para o fim do loop
        code.append(endLabel).append(":" + NL);
        
        return code.toString();
    }



    private String visitAssignStmt(JmmNode node, Void unused) {
        // Verificar se estamos atribuindo a um elemento de array (ex: array[index] = value)
        if (node.getChild(0).getKind().equals(ARRAY_ACCESS_EXPR.getNodeName())) {
            return visitArrayAssignment(node);
        }

        var rhs = exprVisitor.visit(node.getChild(1));

        StringBuilder code = new StringBuilder();

        // code to compute the children
        code.append(rhs.getComputation());

        // code to compute self
        // statement has type of lhs
        var left = node.getChild(0);
        Type thisType = types.getExprType(left);
        String typeString = ollirTypes.toOllirType(thisType);
        var varCode = left.get("name") + typeString;


        if(left.getKind().equals(VAR_REF_EXPR.getNodeName())) {
            String varName = left.get("name");
            boolean isVarJustField = types.isJustField(varName);

            if(isVarJustField){
                //construct putfield
                code.append(ollirTypes.buildPutFunction(varCode,rhs.getCode()));
                return code.toString();
            }
        }

        //if(child0 field) ? contruct putfield

        code.append(varCode);
        code.append(SPACE);

        code.append(ASSIGN);
        code.append(typeString);
        code.append(SPACE);

        code.append(rhs.getCode());

        code.append(END_STMT);

        return code.toString();
    }
    
    /**
     * Lida com atribuições a elementos de array: array[index] = value
     */
    private String visitArrayAssignment(JmmNode node) {
        StringBuilder code = new StringBuilder();
        
        // Nó de acesso ao array no lado esquerdo
        JmmNode arrayAccessNode = node.getChild(0);
        // Array
        JmmNode arrayNode = arrayAccessNode.getChild(0);
        // Índice
        JmmNode indexNode = arrayAccessNode.getChild(1);
        // Valor a ser atribuído
        JmmNode valueNode = node.getChild(1);
        
        // Visitar cada componente para obter a expressão OLLIR
        var arrayResult = exprVisitor.visit(arrayNode);
        var indexResult = exprVisitor.visit(indexNode);
        var valueResult = exprVisitor.visit(valueNode);
        
        // Adicionar o código de computação de cada componente
        code.append(arrayResult.getComputation());
        code.append(indexResult.getComputation());
        code.append(valueResult.getComputation());
        
        // Determinar o tipo do elemento (que deve ser o mesmo do valor)
        Type elementType = types.getExprType(valueNode);
        String typeString = ollirTypes.toOllirType(elementType);
        
        // Construir a atribuição para o elemento do array
        code.append(arrayResult.getCode())
                .append("[").append(indexResult.getCode()).append("]")
                .append(typeString)
                .append(SPACE)
                .append(ASSIGN)
                .append(typeString)
                .append(SPACE)
                .append(valueResult.getCode())
                .append(END_STMT);

        return code.toString();
    }

    private String visitReturn(JmmNode node, Void unused) {
        //MUST CHECK IF IN SYMBOL TABLE FIELDS USE GETFIELD();

        var expr = node.getNumChildren() > 0 ? exprVisitor.visit(node.getChild(0)) : OllirExprResult.EMPTY;
        Type retType = node.getNumChildren() > 0 ? types.getExprType(node.getChild(0)) : new Type("void", false);

        return expr.getComputation() + "ret" + ollirTypes.toOllirType(retType) + SPACE + expr.getCode() + END_STMT;
    }



    private String visitParam(JmmNode node, Void unused) {

        var typeCode = ollirTypes.toOllirType(node.getChild(0));
        var id = node.get("name");

        String code = id + typeCode;

        return code;
    }

    private String visitImport(JmmNode node, Void u) {
        List<String> name = node.getObjectAsList("name", String.class);
        return "import " + String.join(".", name) + END_STMT;
    }

    private String visitVarDecl(JmmNode jmmNode, Void unused) {

        // only for fields
        StringBuilder code = new StringBuilder();


        var typeNode = jmmNode.getChild(0);
        var typeCode = ollirTypes.toOllirType(typeNode);

        // id
        var id = jmmNode.get("name");

        code.append(id).append(typeCode).append(END_STMT);

        return code.toString();
    }



    private String visitMethodDecl(JmmNode node, Void unused) {

        String currentMethod = node.get("name");
        types.setCurrentMethod(currentMethod);
        exprVisitor.setTypesMethod(currentMethod);

        StringBuilder code = new StringBuilder(".method ");

        boolean isPublic = node.getBoolean("isPublic", false);

        if (isPublic) {
            code.append("public ");
        }

        // name
        var name = node.get("name");
        code.append(name);

        // params
        List<JmmNode> params = node.getChildren(PARAM);
        String paramsCode = params.stream()
                .map(this::visit)
                .collect(Collectors.joining(", "));
        code.append("(" + paramsCode + ")");

        // type de retorno
        var returnTypeNode = node.getChild(0);
        var retType = ollirTypes.toOllirType(types.convertType(returnTypeNode));
        code.append(retType);
        code.append(L_BRACKET);


        // rest of its children stmts
        var stmtsCode = node.getChildren(STMT).stream()
                .map(this::visit)
                .collect(Collectors.joining("\n   ", "   ", ""));

        code.append(stmtsCode);
        if(returnTypeNode.get("name").equals("void")) {
            code.append("ret").append(retType).append(END_STMT);
        }
        code.append(R_BRACKET);
        code.append(NL);

        return code.toString();
    }


    private String visitClass(JmmNode node, Void unused) {

        StringBuilder code = new StringBuilder();

        code.append(NL);
        code.append(table.getClassName());
        
        // Adicionar a superclasse se existir
        String superClass = table.getSuper();
        if (superClass != null && !superClass.isEmpty()) {
            code.append(" extends ").append(superClass);
        }
        
        code.append(L_BRACKET);
        
        // Adicionar campos da classe
        for (var field : table.getFields()) {
            String fieldType = ollirTypes.toOllirType(field.getType());
            code.append(".field private ").append(field.getName()).append(fieldType).append(END_STMT);
        }
        
        code.append(NL);
        code.append(NL);

        code.append(buildConstructor());
        code.append(NL);

        for (var child : node.getChildren(METHOD_DECL)) {
            var result = visit(child);
            code.append(result);
        }

        code.append(R_BRACKET);

        return code.toString();
    }

    private String buildConstructor() {

        return """
                .construct %s().V {
                    invokespecial(this, "<init>").V;
                }
                """.formatted(table.getClassName());
    }


    private String visitProgram(JmmNode node, Void unused) {

        StringBuilder code = new StringBuilder();

        node.getChildren().stream()
                .map(this::visit)
                .forEach(code::append);

        return code.toString();
    }

    private String visitExprStmt(JmmNode node, Void unused) {
        var expr = exprVisitor.visit(node.getChild(0));
        return expr.getComputation() ;
    }


    /**
     * Default visitor. Visits every child node and return an empty string.
     *
     * @param node
     * @param unused
     * @return
     */
    private String defaultVisit(JmmNode node, Void unused) {

        StringBuilder result = new StringBuilder();

        for (var child : node.getChildren()) {
            result.append(visit(child));
        }

        return result.toString();
    }
}
