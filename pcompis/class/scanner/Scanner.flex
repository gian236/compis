package scanner;

import java_cup.runtime.Symbol;
import parser.sym;   // CUP genera esta clase con los tokens

%%
%class Scanner
%implements java_cup.runtime.Scanner
%unicode
%public
%line
%column
%function next_token
%type java_cup.runtime.Symbol

%{
// Método para tokens sin valor
private Symbol symbol(int type) {
    return new Symbol(type, yyline, yycolumn);
}

// Método para tokens con valor
private Symbol symbol(int type, Object value) {
    return new Symbol(type, yyline, yycolumn, value);
}

private void printToken(String type) {
    System.out.println(type + " -> \"" + yytext() + "\" " +
        "(line " + yyline + ", column " + yycolumn + ")");
}
%}

%%

/* Espacios y comentarios */
[ \t\r\n]+                     { /* ignorar espacios */ }
"//".*                         { /* comentario de una línea */ }
"/*"([^*]|\*+[^*/])*\*+"/"     { /* comentario de bloque */ }

/* Palabras reservadas */
"int"        { printToken("INT"); return symbol(sym.INT); }
"float"      { printToken("FLOAT"); return symbol(sym.FLOAT); }
"if"         { printToken("IF"); return symbol(sym.IF); }
"else"       { printToken("ELSE"); return symbol(sym.ELSE); }
"while"      { printToken("WHILE"); return symbol(sym.WHILE); }
"return"     { printToken("RETURN"); return symbol(sym.RETURN); }
"void"       { printToken("VOID"); return symbol(sym.VOID); }

/* Identificadores */
[a-zA-Z_][a-zA-Z0-9_]*  { 
    printToken("ID"); 
    return symbol(sym.ID, yytext()); 
}

/* Literales */
[0-9]+\.[0-9]+([eE][+-]?[0-9]+)? { 
    printToken("FLOAT_LIT"); 
    return symbol(sym.FLOAT_LIT, Float.parseFloat(yytext())); 
}
[0-9]+ { 
    printToken("INT_LIT"); 
    return symbol(sym.INT_LIT, Integer.parseInt(yytext())); 
}
\"([^\"\\]|\\.)*\" { 
    printToken("STRING_LIT"); 
    return symbol(sym.STRING_LIT, yytext()); 
}

/* Operadores */
"==" { printToken("EQ"); return symbol(sym.EQ); }
"!=" { printToken("NEQ"); return symbol(sym.NEQ); }
"<=" { printToken("LEQ"); return symbol(sym.LEQ); }
">=" { printToken("GEQ"); return symbol(sym.GEQ); }
"<"  { printToken("LT"); return symbol(sym.LT); }
">"  { printToken("GT"); return symbol(sym.GT); }
"&&" { printToken("AND"); return symbol(sym.AND); }
"||" { printToken("OR"); return symbol(sym.OR); }
"!"  { printToken("NOT"); return symbol(sym.NOT); }
"+"  { printToken("PLUS"); return symbol(sym.PLUS); }
"-"  { printToken("MINUS"); return symbol(sym.MINUS); }
"*"  { printToken("MULT"); return symbol(sym.MULT); }
"/"  { printToken("DIV"); return symbol(sym.DIV); }
"%"  { printToken("MOD"); return symbol(sym.MOD); }
"="  { printToken("ASSIGN"); return symbol(sym.ASSIGN); }

/* Puntuación */
"(" { printToken("LPAREN"); return symbol(sym.LPAREN); }
")" { printToken("RPAREN"); return symbol(sym.RPAREN); }
"{" { printToken("LBRACE"); return symbol(sym.LBRACE); }
"}" { printToken("RBRACE"); return symbol(sym.RBRACE); }
"[" { printToken("LBRACKET"); return symbol(sym.LBRACKET); }
"]" { printToken("RBRACKET"); return symbol(sym.RBRACKET); }
"," { printToken("COMMA"); return symbol(sym.COMMA); }
";" { printToken("SEMICOLON"); return symbol(sym.SEMICOLON); }

/* Fin de archivo */
<<EOF>> { return symbol(sym.EOF); }

/* Errores léxicos */
. {
    System.err.println("Lexical error: '" + yytext() + "' at line " + yyline + ", column " + yycolumn);
}