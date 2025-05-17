package pt.up.fe.comp2025.symboltable;

import pt.up.fe.comp.jmm.analysis.table.Symbol;
import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.specs.util.SpecsCheck;
import pt.up.fe.specs.util.exceptions.NotImplementedException;

import java.util.*;
import java.util.stream.Collectors;


//mudanças mínimas
public class JmmSymbolTable extends AJmmSymbolTable {

    private final String className;
    private final List<String> methods;
    private final Map<String, Type> returnTypes;
    private final Map<String, List<Symbol>> params;
    private final Map<String, List<Symbol>> locals;
    private final String sup;
    private final List<String> imports;
    private final List<Symbol> fields;

    private List<String> packages;

    public JmmSymbolTable(String className,
                          List<String> methods,
                          Map<String, Type> returnTypes,
                          Map<String, List<Symbol>> params,
                          Map<String, List<Symbol>> locals,
                          String sup,
                          List<String> imports,
                          List<Symbol> fields) {

        this.className = className;
        this.methods = methods;
        this.returnTypes = returnTypes;
        this.params = params;
        this.locals = locals;
        this.sup = sup;
        this.imports = imports;
        this.fields = fields;
        this.packages = getPackagesNames(imports);
    }

    @Override
    public List<String> getImports() {
        return imports;
    }

    @Override
    public String getClassName() {
        return className;
    }

    @Override
    public String getSuper() {
        return sup;
    }

    @Override
    public List<Symbol> getFields() {
        return fields;
    }


    @Override
    public List<String> getMethods() {
        return methods;
    }


    @Override
    public Type getReturnType(String methodSignature) {
        if (returnTypes.containsKey(methodSignature)) {
            return returnTypes.get(methodSignature);
        }
        return null;
    }

    @Override
    public List<Symbol> getParameters(String methodSignature) {
        return params.get(methodSignature);
    }

    @Override
    public List<Symbol> getLocalVariables(String methodSignature) {
        return locals.get(methodSignature);
    }

    @Override
    public String toString() {
        return print();
    }


    public Boolean isClassImported(){
        if (packages == null) return false;
        String superVar = this.getSuper();
        for (String imp : packages) {
            if (imp.equals(superVar)) {
                return true;
            }
        }
        return false;
    }

    public List<String> getPackagesNames(List<String> imports) {
        return imports.stream()
                .map(importStr -> {
                    String[] parts = importStr.split("\\.");
                    return parts[parts.length - 1]; // Get the last part of the package
                })
                .toList();
    }


    public boolean isJustField(String methodSignature, String variable){

        boolean isField = false;
        boolean isLocal = false;

        for(var field : this.getFields()) {
            if (field.getName().equals(variable )) {
                isField = true;
                break;
            }
        }

        for(var param : this.getParameters(methodSignature)) {
            if (param.getName().equals( variable)) {
                isLocal = true;
                break;
            }
        }

        for(var local : this.getLocalVariables(methodSignature)) {
            if (local.getName().equals( variable)) {
                isLocal = true;
                break;
            }
        }

        return isField && !isLocal;
    }

    //if not local add static attribute
     public Type findVariable(String varName , String methodSignature) {

         if (params.containsKey(methodSignature)) {
             List<Symbol> paramsList = params.get(methodSignature);
             for (Symbol s : paramsList) {
                 if (s.getName().equals(varName)) {
                     return s.getType();
                 }
             }
         }

         if (locals.containsKey(methodSignature)) {
             List<Symbol> localsList = locals.get(methodSignature);
             for (Symbol s : localsList) {
                 if (s.getName().equals(varName)) {
                     return s.getType();
                 }
             }
         }

         if (fields != null) {
             for (Symbol s : fields) {
                 if (s.getName().equals(varName)) {
                     return s.getType();
                 }
             }
         }

         //if (className.equals(varName)) {
    //      return new Type(className, false);}

        //if (import.constains(varName)) {~
         if(className.equals(varName)){
                Type t = new Type(className, false);
                t.putObject("isImported", this.isClassImported());
                t.putObject("isStatic", true);
                return t;
         }
         //sublist and then check if contains
         if(packages.contains(varName)){
             Type t = new Type(varName, false);
             t.putObject("isImported", true);
             t.putObject("isStatic", true);
             return t;
         }

        return  null;
    }

    public List<String> getPackages() {
        return this.packages;
    }



}
