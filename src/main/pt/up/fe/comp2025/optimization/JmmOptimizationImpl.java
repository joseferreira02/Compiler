package pt.up.fe.comp2025.optimization;

import pt.up.fe.comp.jmm.analysis.JmmSemanticsResult;
import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.ast.JmmNodeImpl;
import pt.up.fe.comp.jmm.ollir.JmmOptimization;
import pt.up.fe.comp.jmm.ollir.OllirResult;
import pt.up.fe.comp2025.CompilerConfig;
import pt.up.fe.comp2025.ast.Kind;
import pt.up.fe.comp2025.optimization.AST.ConstantFolding;
import pt.up.fe.comp2025.optimization.AST.ConstantPropagation;

import java.util.Collections;

public class JmmOptimizationImpl implements JmmOptimization {
    public JmmSemanticsResult optimize(JmmSemanticsResult semanticsResult) {
        var constantFolding = new ConstantFolding();
        var constantPropagation = new ConstantPropagation();

        var optimizationsEnabled = semanticsResult.getConfig().getOrDefault("optimize", "false");
        if (optimizationsEnabled.equals("false")) {
            return semanticsResult;
        }

        boolean iterationHasModifications;
        do {
            iterationHasModifications = constantPropagation.visit(semanticsResult.getRootNode(), semanticsResult.getSymbolTable());
            iterationHasModifications |= constantFolding.visit(semanticsResult.getRootNode(), null);
        } while (iterationHasModifications);

        return semanticsResult;
    }

    @Override
    public OllirResult toOllir(JmmSemanticsResult semanticsResult) {
        // Create visitor that will generate the OLLIR code
        var visitor = new OllirGeneratorVisitor(semanticsResult.getSymbolTable());

        // Visit the AST and obtain OLLIR code
        var ollirCode = visitor.visit(semanticsResult.getRootNode());

        //System.out.println("\nOLLIR:\n\n" + ollirCode);

        return new OllirResult(semanticsResult, ollirCode, Collections.emptyList());
    }

    @Override
    public OllirResult optimize(OllirResult ollirResult) {

        //TODO: Do your OLLIR-based optimizations here

        return ollirResult;
    }


}
