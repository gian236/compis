# Generated from SimpleCalc.g4 by ANTLR 4.13.2
from antlr4 import *
if "." in __name__:
    from .SimpleCalcParser import SimpleCalcParser
else:
    from SimpleCalcParser import SimpleCalcParser

# This class defines a complete listener for a parse tree produced by SimpleCalcParser.
class SimpleCalcListener(ParseTreeListener):

    # Enter a parse tree produced by SimpleCalcParser#prog.
    def enterProg(self, ctx:SimpleCalcParser.ProgContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#prog.
    def exitProg(self, ctx:SimpleCalcParser.ProgContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#AddSub.
    def enterAddSub(self, ctx:SimpleCalcParser.AddSubContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#AddSub.
    def exitAddSub(self, ctx:SimpleCalcParser.AddSubContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#ToTerm.
    def enterToTerm(self, ctx:SimpleCalcParser.ToTermContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#ToTerm.
    def exitToTerm(self, ctx:SimpleCalcParser.ToTermContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#ToFactor.
    def enterToFactor(self, ctx:SimpleCalcParser.ToFactorContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#ToFactor.
    def exitToFactor(self, ctx:SimpleCalcParser.ToFactorContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#MulDiv.
    def enterMulDiv(self, ctx:SimpleCalcParser.MulDivContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#MulDiv.
    def exitMulDiv(self, ctx:SimpleCalcParser.MulDivContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#Number.
    def enterNumber(self, ctx:SimpleCalcParser.NumberContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#Number.
    def exitNumber(self, ctx:SimpleCalcParser.NumberContext):
        pass


    # Enter a parse tree produced by SimpleCalcParser#Parens.
    def enterParens(self, ctx:SimpleCalcParser.ParensContext):
        pass

    # Exit a parse tree produced by SimpleCalcParser#Parens.
    def exitParens(self, ctx:SimpleCalcParser.ParensContext):
        pass



del SimpleCalcParser