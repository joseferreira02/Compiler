grammar Javamm;

@header {
    package pt.up.fe.comp2025;
}

CLASS : 'class' ;
INT : 'int' ;
BOOLEAN : 'boolean';
PUBLIC : 'public' ;
RETURN : 'return' ;
IMPORT : 'import' ;
ARRAY : '[]';

INTEGER : [0-9]+ ;
ID : [a-zA-Z]+ ;

WS : [ \t\n\r\f]+ -> skip ;

program
    : classDecl EOF
    ;


classDecl
    : CLASS name=ID
        '{'
        methodDecl*
        '}'
    ;

varDecl
    : type name=ID ';'
    ;

type
    : name= INT
    | type name=ARRAY+
    | name= BOOLEAN
    ;


methodDecl locals[boolean isPublic=false]
    : (PUBLIC {$isPublic=true;})?
        type name=ID
        '(' param ')'
        '{' varDecl* stmt* '}'
    ;

importDecl
    :IMPORT name=ID('.'ID)* ';'
    ;


param
    : type name=ID
    ;

stmt
    : expr '=' expr ';' #AssignStmt //
    | expr ';' #ExprStmt
    | RETURN expr ';' #ReturnStmt
    ;

expr
    : value='!' expr #Negation
    | '(' expr ')' #Parenthesis
    | expr '[' expr ']' #ArrayAccess
    | value = 'new' type ('[' expr? ']')* #ArrayCreation // NEEDS FIXING
    //| value = 'new' name=ID '()' #ObjectCreation
    | '[' expr( ',' expr)* ']' #ArrayInit
    | expr op=('*' | '/') expr #BinaryExpr //
    | expr op= ('+' | '-') expr #BinaryExpr //
    | expr op=('>' | '<'  | '==' | '!=' ) expr #RelationalExpr
    | expr op=('&&' | '||' ) expr #LogicalExpr
    | value=INTEGER #IntegerLiteral //
    | name=ID #VarRefExpr //
    ;

