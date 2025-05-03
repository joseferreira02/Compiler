// Generated from c:/Users/Utilizador/Desktop/COMP1/comp2025-9f/src/main/antlr/comp2025/grammar/Javamm.g4 by ANTLR 4.13.1

    package pt.up.fe.comp2025;

import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link JavammParser}.
 */
public interface JavammListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link JavammParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(JavammParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(JavammParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#importDecl}.
	 * @param ctx the parse tree
	 */
	void enterImportDecl(JavammParser.ImportDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#importDecl}.
	 * @param ctx the parse tree
	 */
	void exitImportDecl(JavammParser.ImportDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#classDecl}.
	 * @param ctx the parse tree
	 */
	void enterClassDecl(JavammParser.ClassDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#classDecl}.
	 * @param ctx the parse tree
	 */
	void exitClassDecl(JavammParser.ClassDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#methodDecl}.
	 * @param ctx the parse tree
	 */
	void enterMethodDecl(JavammParser.MethodDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#methodDecl}.
	 * @param ctx the parse tree
	 */
	void exitMethodDecl(JavammParser.MethodDeclContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#varDecl}.
	 * @param ctx the parse tree
	 */
	void enterVarDecl(JavammParser.VarDeclContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#varDecl}.
	 * @param ctx the parse tree
	 */
	void exitVarDecl(JavammParser.VarDeclContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ScopeStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterScopeStmt(JavammParser.ScopeStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ScopeStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitScopeStmt(JavammParser.ScopeStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code AssignStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterAssignStmt(JavammParser.AssignStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code AssignStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitAssignStmt(JavammParser.AssignStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ExprStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterExprStmt(JavammParser.ExprStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ExprStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitExprStmt(JavammParser.ExprStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ReturnStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterReturnStmt(JavammParser.ReturnStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ReturnStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitReturnStmt(JavammParser.ReturnStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code IfStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterIfStmt(JavammParser.IfStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code IfStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitIfStmt(JavammParser.IfStmtContext ctx);
	/**
	 * Enter a parse tree produced by the {@code WhileStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void enterWhileStmt(JavammParser.WhileStmtContext ctx);
	/**
	 * Exit a parse tree produced by the {@code WhileStmt}
	 * labeled alternative in {@link JavammParser#stmt}.
	 * @param ctx the parse tree
	 */
	void exitWhileStmt(JavammParser.WhileStmtContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#ifClause}.
	 * @param ctx the parse tree
	 */
	void enterIfClause(JavammParser.IfClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#ifClause}.
	 * @param ctx the parse tree
	 */
	void exitIfClause(JavammParser.IfClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#elseIfClause}.
	 * @param ctx the parse tree
	 */
	void enterElseIfClause(JavammParser.ElseIfClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#elseIfClause}.
	 * @param ctx the parse tree
	 */
	void exitElseIfClause(JavammParser.ElseIfClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#elseClause}.
	 * @param ctx the parse tree
	 */
	void enterElseClause(JavammParser.ElseClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#elseClause}.
	 * @param ctx the parse tree
	 */
	void exitElseClause(JavammParser.ElseClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#param}.
	 * @param ctx the parse tree
	 */
	void enterParam(JavammParser.ParamContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#param}.
	 * @param ctx the parse tree
	 */
	void exitParam(JavammParser.ParamContext ctx);
	/**
	 * Enter a parse tree produced by {@link JavammParser#type}.
	 * @param ctx the parse tree
	 */
	void enterType(JavammParser.TypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link JavammParser#type}.
	 * @param ctx the parse tree
	 */
	void exitType(JavammParser.TypeContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BooleanLiteral}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterBooleanLiteral(JavammParser.BooleanLiteralContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BooleanLiteral}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitBooleanLiteral(JavammParser.BooleanLiteralContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ArrayAccessExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterArrayAccessExpr(JavammParser.ArrayAccessExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ArrayAccessExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitArrayAccessExpr(JavammParser.ArrayAccessExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code NewObjectExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterNewObjectExpr(JavammParser.NewObjectExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code NewObjectExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitNewObjectExpr(JavammParser.NewObjectExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code BinaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterBinaryExpr(JavammParser.BinaryExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code BinaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitBinaryExpr(JavammParser.BinaryExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code Grouping}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterGrouping(JavammParser.GroupingContext ctx);
	/**
	 * Exit a parse tree produced by the {@code Grouping}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitGrouping(JavammParser.GroupingContext ctx);
	/**
	 * Enter a parse tree produced by the {@code UnaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterUnaryExpr(JavammParser.UnaryExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code UnaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitUnaryExpr(JavammParser.UnaryExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ArrayExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterArrayExpr(JavammParser.ArrayExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ArrayExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitArrayExpr(JavammParser.ArrayExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code MemberAccess}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterMemberAccess(JavammParser.MemberAccessContext ctx);
	/**
	 * Exit a parse tree produced by the {@code MemberAccess}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitMemberAccess(JavammParser.MemberAccessContext ctx);
	/**
	 * Enter a parse tree produced by the {@code NewArrayExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterNewArrayExpr(JavammParser.NewArrayExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code NewArrayExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitNewArrayExpr(JavammParser.NewArrayExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code VarRefExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterVarRefExpr(JavammParser.VarRefExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code VarRefExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitVarRefExpr(JavammParser.VarRefExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code CallExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterCallExpr(JavammParser.CallExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code CallExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitCallExpr(JavammParser.CallExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code IntegerLiteral}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterIntegerLiteral(JavammParser.IntegerLiteralContext ctx);
	/**
	 * Exit a parse tree produced by the {@code IntegerLiteral}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitIntegerLiteral(JavammParser.IntegerLiteralContext ctx);
	/**
	 * Enter a parse tree produced by the {@code ThisExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterThisExpr(JavammParser.ThisExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code ThisExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitThisExpr(JavammParser.ThisExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code TernaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterTernaryExpr(JavammParser.TernaryExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code TernaryExpr}
	 * labeled alternative in {@link JavammParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitTernaryExpr(JavammParser.TernaryExprContext ctx);
}