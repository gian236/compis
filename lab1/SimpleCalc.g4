grammar SimpleCalc;

prog: expr EOF;

expr
  : expr op=('+'|'-') term   # AddSub
  | term                     # ToTerm
  ;

term
  : term op=('*'|'/') factor # MulDiv
  | factor                   # ToFactor
  ;

factor
  : NUMBER                   # Number
  | '(' expr ')'             # Parens
  ;

NUMBER : [0-9]+ ;
WS     : [ \t\n\r]+ -> skip ;
