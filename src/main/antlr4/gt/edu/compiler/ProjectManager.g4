grammar ProjectManager;


program
    : PROYECTO STRING LBRACE statement* RBRACE EOF
    ;

statement
    : taskDecl
    | resourceDecl
    | assignStmt
    | milestoneDecl
    | reportStmt
    ;

taskDecl
    : TAREA ID DURACION INT (DEPENDE idList)? SEMI
    ;

resourceDecl
    : RECURSO ID (ROL STRING)? SEMI
    ;

assignStmt
    : ASIGNAR ID A ID SEMI
    ;

milestoneDecl
    : HITO ID FECHA STRING SEMI
    ;

reportStmt
    : REPORTE SEMI
    ;

idList
    : ID (COMMA ID)*
    ;

PROYECTO : 'proyecto';
TAREA    : 'tarea';
DURACION : 'duracion';
DEPENDE  : 'depende';
RECURSO  : 'recurso';
ROL      : 'rol';
ASIGNAR  : 'asignar';
A        : 'a';
HITO     : 'hito';
FECHA    : 'fecha';
REPORTE  : 'reporte';

LBRACE : '{';
RBRACE : '}';
SEMI   : ';';
COMMA  : ',';

ID     : [a-zA-Z_][a-zA-Z0-9_]*;
INT    : [0-9]+;
STRING : '"' (~["\\] | '\\' .)* '"';

WS      : [ \t\r\n]+ -> skip;
COMMENT : '//' ~[\r\n]* -> skip;
