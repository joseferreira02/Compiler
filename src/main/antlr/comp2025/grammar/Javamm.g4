grammar Javamm;

@header {
    package pt.up.fe.comp2025;
}

// keywords
BOOL : 'boolean' ;
CLASS : 'class' ;
ELSE : 'else' ;
EXTENDS : 'extends' ;
FALSE : 'false' ;
IF : 'if' ;
IMPORT : 'import' ;
INT : 'int' ;
NEW : 'new' ;
PUBLIC : 'public' ;
RETURN : 'return' ;
STATIC : 'static' ;
THIS : 'this' ;
TRUE : 'true' ;
VOID : 'void' ;
WHILE : 'while' ;


// symbols
SEMI : ';' ;
COLON: ':' ;
COMMA : ',' ;
DOT : '.' ;
ELLIPSIS : '...' ;
LCURLY : '{' ;
RCURLY : '}' ;
LPAREN : '(' ;
RPAREN : ')' ;
LBRACKET : '[' ;
RBRACKET : ']' ;

WS : [ \t\n\r\f]+ -> skip ;


// identifier
ID : ([_$] | LETTER) ([_$] | LETTER | DEC_DIGIT)* ;
LETTER : [a-zA-Z] ;

// numbers
INTEGER
    : '0'                       // zero
    | [1-9] DEC_DIGIT*          // decimal numbers
    | '0' [Bb] BIN_DIGIT+       // binary numbers
    ;

BIN_DIGIT : [01] ;
DEC_DIGIT : [0-9] ;

// operators
EQUALS : '=';
PLUS : '+' ;
MINUS : '-' ;
MUL : '*' ;
DIV : '/' ;
MOD: '%' ;
NOT : '!' ;
EQ : '==' ;
NEQ : '!=' ;
LT : '<' ;
LEQ : '<=' ;
GT : '>' ;
GEQ : '>=' ;
AND : '&&' ;
OR : '||' ;
TERN: '?' ;

// comments
EOL_COMMENT : '//' ~[\r\n]* -> skip ; // end-of-line comments
ML_COMMENT : '/*' .*? '*/' -> skip ;  // multi-line comments

program
    : importDecl* classDecl EOF
    ;

importDecl
    : IMPORT name+= ID (DOT name+= ID)* SEMI
    ;

classDecl
    : CLASS name= ID (EXTENDS superName= ID)?
      LCURLY
        varDecl*
        methodDecl*
      RCURLY
    ;

methodDecl locals[boolean isPublic= false, boolean isStatic= false]
    : (PUBLIC {$isPublic= true;})? (STATIC {$isStatic= true;})? // modifiers
      type name= ID
      LPAREN (param (COMMA param)*)? RPAREN
      LCURLY
        varDecl*
        stmt*
      RCURLY
    ;

varDecl
    : type name=ID SEMI
    ;

stmt
    : LCURLY stmt* RCURLY                   #ScopeStmt
    | expr EQUALS expr SEMI                 #AssignStmt
    | expr SEMI                             #ExprStmt
    | RETURN expr SEMI                      #ReturnStmt
    | ifClause elseIfClause* elseClause     #IfStmt
    | WHILE LPAREN expr RPAREN stmt         #WhileStmt
    ;

ifClause
    : IF LPAREN expr RPAREN stmt
    ;

elseIfClause
    : ELSE IF LPAREN expr RPAREN stmt
    ;

elseClause
    : ELSE stmt
    ;

// A type followed by an identifier (the name of a variable).
param
    : type name= ID
    ;

type locals[boolean isArray= false, boolean isVariadic= false]
    : name= BOOL
    | name= INT (LBRACKET RBRACKET {$isArray= true;} | ELLIPSIS {$isArray= true; $isVariadic= true;})?
    | name= VOID
    | name= ID (LBRACKET RBRACKET {$isArray= true;} | ELLIPSIS {$isArray= true; $isVariadic= true;})?
    ;

expr
    : value= INTEGER                                            #IntegerLiteral     // e.g. 2
    | value= (TRUE | FALSE)                                     #BooleanLiteral     // e.g. true
    | name= ID                                                  #VarRefExpr         // e.g. a
    | THIS                                                      #ThisExpr           // e.g. this
    | LBRACKET (expr (COMMA expr)* )? RBRACKET                  #ArrayExpr          // e.g. [1, 2, 3, 4]
    | NEW name= ID LPAREN RPAREN                                #NewObjectExpr      // e.g. new Object()
    | NEW type LBRACKET expr RBRACKET                           #NewArrayExpr       // e.g. new int[3]
    | expr LBRACKET index= expr RBRACKET                        #ArrayAccessExpr    // e.g. a[2]
    | expr DOT name= ID                                         #MemberAccess       // e.g. a.length
    | expr DOT name= ID LPAREN (expr (COMMA expr)*)? RPAREN     #CallExpr           // e.g. a.func()
    | LPAREN expr RPAREN                                        #Grouping           // e.g. (a + b)
    | op= (NOT | PLUS | MINUS) expr                             #UnaryExpr          // e.g. !true
    | expr op= (MUL | DIV | MOD) expr                           #BinaryExpr         // e.g. a * b
    | expr op= (PLUS | MINUS) expr                              #BinaryExpr         // e.g. a + b
    | expr op= (LT | LEQ | GT | GEQ) expr                       #BinaryExpr         // e.g. a < b
    | expr op= (EQ | NEQ) expr                                  #BinaryExpr         // e.g. a == b
    | expr op= AND expr                                         #BinaryExpr         // e.g. a && b
    | expr op= OR expr                                          #BinaryExpr         // e.g. a || b
    | expr TERN expr COLON expr                                 #TernaryExpr        // e.g. a ? b : c
    ;
