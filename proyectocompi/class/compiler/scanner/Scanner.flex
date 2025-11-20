%% 
%class Scanner
%unicode
%public
%function nextToken
%type String
%line
%column

// Palabras reservadas
KEYWORD = int|float|if|else|while|return|void

// Identificadores
ID = [a-zA-Z_][a-zA-Z0-9_]*

// Literales
INT_LIT = [0-9]+
FLOAT_LIT = [0-9]+"."[0-9]+
STRING_LIT = \"([^\"\\]|\\.)*\"

// Whitespace y comentarios ignorados
WHITESPACE = [ \t\r\n]+
COMMENT_SL = "//".*
COMMENT_ML = "/*"([^*]|\*+[^*/])*\*+"/"

%%

{WHITESPACE} { /* ignore */ }
{COMMENT_SL}  { /* ignore */ }
{COMMENT_ML}  { /* ignore */ }

"int"        { return "INT"; }
"float"      { return "FLOAT"; }
"if"         { return "IF"; }
"else"       { return "ELSE"; }
"while"      { return "WHILE"; }
"return"     { return "RETURN"; }
"void"       { return "VOID"; }

{ID}         { return "ID(" + yytext() + ")"; }
{INT_LIT}    { return "INT_LIT(" + yytext() + ")"; }
{FLOAT_LIT}  { return "FLOAT_LIT(" + yytext() + ")"; }
{STRING_LIT} { return "STRING_LIT(" + yytext() + ")"; }

// Operadores
"==" { return "EQ"; }
"!=" { return "NEQ"; }
"<=" { return "LEQ"; }
">=" { return "GEQ"; }
"<"  { return "LT"; }
">"  { return "GT"; }
"&&" { return "AND"; }
"||" { return "OR"; }
"!"  { return "NOT"; }
"="  { return "ASSIGN"; }

"+" { return "PLUS"; }
"-" { return "MINUS"; }
"*" { return "MULT"; }
"/" { return "DIV"; }
"%" { return "MOD"; }

// Puntuación
"(" { return "LPAREN"; }
")" { return "RPAREN"; }
"{" { return "LBRACE"; }
"}" { return "RBRACE"; }
"[" { return "LBRACKET"; }
"]" { return "RBRACKET"; }
"," { return "COMMA"; }
";" { return "SEMICOLON"; }

.   { return "UNKNOWN(" + yytext() + ")"; }
