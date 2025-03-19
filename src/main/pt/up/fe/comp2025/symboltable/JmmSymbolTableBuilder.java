package pt.up.fe.comp2025.symboltable;

import pt.up.fe.comp.jmm.analysis.table.Symbol;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.comp.jmm.report.Stage;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.specs.util.SpecsCheck;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static pt.up.fe.comp2025.ast.Kind.*;

public class JmmSymbolTableBuilder {

    // In case we want to already check for some semantic errors during symbol table building.
    private List<Report> reports;

    public List<Report> getReports() {
        return reports;
    }

    private static Report newError(JmmNode node, String message) {
        return Report.newError(
                Stage.SEMANTIC,
                node.getLine(),
                node.getColumn(),
                message,
                null);
    }

    public JmmSymbolTable build(JmmNode root) {

        reports = new ArrayList<>();

        // TODO: After your grammar supports more things inside the program (e.g., imports) you will have to change this
        List<String> imports = root.getChildren().stream().filter(IMPORT_DECL::check)
                .map(node -> node.getObjectAsList("name", String.class).toString())
                .toList();

        var classDecl = root.getChildren().stream().filter(node -> !IMPORT_DECL.check(node))
                .findFirst().orElseThrow(null);

        System.out.println(classDecl.toTree()); // TEMP

        SpecsCheck.checkArgument(Kind.CLASS_DECL.check(classDecl), () -> "Expected a class declaration: " + classDecl);
        String className = classDecl.get("name");
        var methods = buildMethods(classDecl);
        var returnTypes = buildReturnTypes(classDecl);
        var params = buildParams(classDecl);
        var locals = buildLocals(classDecl);
        var sup = buildSuper(classDecl);
        var fields = buildFields(classDecl);

        return new JmmSymbolTable(className, methods, returnTypes, params, locals, sup, imports, fields);
    }


    private Map<String, Type> buildReturnTypes(JmmNode classDecl) {
        Map<String, Type> map = new HashMap<>();

        for (var method : classDecl.getChildren(METHOD_DECL)) {
            var name = method.get("name");
            map.put(name, getReturnType(method));
        }

        return map;
    }


    private Map<String, List<Symbol>> buildParams(JmmNode classDecl) {
        Map<String, List<Symbol>> map = new HashMap<>();

        for (var method : classDecl.getChildren(METHOD_DECL)) {
            var name = method.get("name");

            var params = method.getChildren(PARAM).stream()
                    // TODO: When you support new types, this code has to be updated
                    .map(param -> new Symbol(getType((JmmNode) param.getObject("name")), param.get("name")))
                    .toList();

            map.put(name, params);
        }

        return map;
    }

    private Map<String, List<Symbol>> buildLocals(JmmNode classDecl) {

        var map = new HashMap<String, List<Symbol>>();

        for (var method : classDecl.getChildren(METHOD_DECL)) {
            var name = method.get("name");
            var locals = method.getChildren(VAR_DECL).stream()
                    .map(varDecl -> {
                        var symbolNode = varDecl.getChild(0);
                        var varName = symbolNode.get("name");
                        var typeNode = symbolNode.getChild(0);
                        var varType = getType(typeNode);

                        return new Symbol(varType, varName);
                    })
                    .toList();

            map.put(name, locals);
        }

        return map;
    }

    private List<String> buildMethods(JmmNode classDecl) {

        var methods = classDecl.getChildren(METHOD_DECL).stream()
                .map(method -> method.get("name"))
                .toList();

        return methods;
    }

    private String buildSuper(JmmNode classDecl) {
        if (classDecl.hasAttribute("superName")){
            return classDecl.get("superName");
        }
        return null;
    }

    private List<Symbol> buildFields(JmmNode classDecl){
        List<Symbol> fields = new ArrayList<>();

        for (var varDecl : classDecl.getChildren(VAR_DECL)){
            var symbolNode = varDecl.getChild(0);
            var fieldName = symbolNode.get("name");
            var fieldTypeNode = symbolNode.getChild(0);
            var fieldType = getType(fieldTypeNode);

            fields.add(new Symbol(fieldType, fieldName));
        }
        return fields;
    }

    private static Type getReturnType(JmmNode node) {
        SpecsCheck.checkArgument(METHOD_DECL.check(node), () -> "Expected a method declaration: " + node);
        if (node.getNumChildren() == 0){
            return new Type("void", false);
        }
        JmmNode child = node.getChild(0);
        return getType(child);
    }

    private static Type getType(JmmNode node) {
        String nodeKind = node.getKind();

        if ("IntArrayType".equals(nodeKind)) {
            return new Type(TypeUtils.newIntType().toString(), true);
        }
        if ("IntVarArgType".equals(nodeKind)) {
            return new Type("vararg", true);
        }
        if ("BoolType".equals(nodeKind)) {
            return new Type(TypeUtils.newBoolType().toString(), false);
        }
        if ("IntType".equals(nodeKind)) {
            return new Type(TypeUtils.newIntType().toString(), false);
        }
        if ("CustomType".equals(nodeKind)) {
            return new Type(node.get("val"), false);
        }
        if ("StringType".equals(nodeKind)) {
            return new Type(TypeUtils.newStringType().toString(), false);
        }

        // Handle generic "Type" nodes
        if ("Type".equals(nodeKind)) {
            // Retrieve the "name" and "isArray" attributes from the Type node
            String typeName = node.get("name"); // Get the type name (e.g., "int", "boolean")
            boolean isArray = Boolean.parseBoolean(node.getOptional("isArray").orElse("false")); // Check if it's an array
            return new Type(typeName, isArray);
        }

        return null;
    }



}
