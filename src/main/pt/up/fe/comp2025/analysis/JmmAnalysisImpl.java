package pt.up.fe.comp2025.analysis;

import pt.up.fe.comp.jmm.analysis.JmmAnalysis;
import pt.up.fe.comp.jmm.analysis.JmmSemanticsResult;
import pt.up.fe.comp.jmm.analysis.table.SymbolTable;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp.jmm.parser.JmmParserResult;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.comp.jmm.report.ReportType;
import pt.up.fe.comp.jmm.report.Stage;
import pt.up.fe.comp2025.analysis.passes.*;
import pt.up.fe.comp2025.symboltable.JmmSymbolTableBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the semantic analysis stage.
 */
public class JmmAnalysisImpl implements JmmAnalysis {


    /**
     * Analysis passes that will be applied to the AST.
     *
     * @param table
     * @return
     */
    private List<AnalysisVisitor> buildPasses(SymbolTable table) {
        return List.of(new UndeclaredVariable(),new BinaryExprError(), new ReturnTypeCheck(), new MethodCallCheck(),new AssignmentCompatibilityCheck(),new ConditionTypeCheck(),new ArrayAccess());
    }

    @Override
    public JmmSemanticsResult buildSymbolTable(JmmParserResult parserResult) {
        JmmNode rootNode = parserResult.getRootNode();
        //printTree(rootNode,0);

        var symbolTableBuilder = new JmmSymbolTableBuilder();
        SymbolTable table = symbolTableBuilder.build(rootNode);

        List<Report> reports = symbolTableBuilder.getReports();


        //errors
        if (!reports.isEmpty()) {
            System.out.println("Symbol Table Reports:");
            reports.forEach(System.out::println);
        }


        return new JmmSemanticsResult(parserResult, table, reports);
    }

    @Override
    public JmmSemanticsResult semanticAnalysis(JmmSemanticsResult semanticsResult) {

        var table = semanticsResult.getSymbolTable();

        var analysisVisitors = buildPasses(table);

        var rootNode = semanticsResult.getRootNode();

        var reports = new ArrayList<Report>();

        // This is a simple implementation that assumes all passes are implemented as visitors, each one making a full visit of the AST.
        // There are other implementations that reduce the number of full AST visits, this is not required for the work, but a nice challenge if you want to try.
        for (var analysisVisitor : analysisVisitors) {
            try {
                var passReports = analysisVisitor.analyze(rootNode, table);

                // DEBUG: Print reports after each analysis pass
                if (!passReports.isEmpty()) {
                    System.out.println("Reports from " + analysisVisitor.getClass().getSimpleName() + ":");
                    passReports.forEach(System.out::println);
                }

                var hasSymbolTableErrors = passReports.stream()
                        .anyMatch(report -> report.getType() == ReportType.ERROR);


                reports.addAll(passReports);




                // Return early in case of error report
                if (hasSymbolTableErrors) {
                    System.out.println("Found errors: " + reports);
                    return new JmmSemanticsResult(semanticsResult, reports);
                }

            } catch (Exception e) {
                reports.add(Report.newError(Stage.SEMANTIC,
                        -1,
                        -1,
                        "Problem while executing analysis pass '" + analysisVisitor.getClass() + "'",
                        e)
                );
                System.out.println("Exception: " + reports);
            }

        }


        return new JmmSemanticsResult(semanticsResult, reports);
    }


    private void printTree(JmmNode node, int level) {
        // Print the current node with indentation
        String s = " ";
        if (node.hasAttribute("name")) s += "[" + node.get("name")+"]";
        System.out.println("  ".repeat(level) + node.getKind() + " " + s);

        // Recursively print each child node
        for (JmmNode child : node.getChildren()) {
            printTree(child, level + 1);
        }
    }





}
