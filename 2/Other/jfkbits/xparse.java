package jfkbits;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;

import jfkbits.LispParser.Expr;
import jfkbits.LispParser.ParseException;

public class xparse {
  public static void main(String[] args) {
    // Read all of STDIN into a string
    StringBuilder sb = new StringBuilder();
    try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
      char[] buf = new char[4096];
      int n;
      while ((n = br.read(buf)) != -1) {
        sb.append(buf, 0, n);
      }
    } catch (IOException e) {
      //  in case of error: print 0
      System.out.println("\"parser error\"");
      return;
    }

    // one Example
//    LispTokenizer tzr = new LispTokenizer(sb.toString());
    LispTokenizer tzr = new LispTokenizer("((x = 1.0) x)");
    LispParser parser = new LispParser(tzr);

    try {
      LispParser.Expr example = parser.parseExpr();
      // is it valid?
      // yes -> "belongs"
      // no -> parser error
      boolean isAProgram = isProgram(example);
      if (isAProgram) {
        System.out.println("\"belongs\"");
      } else {
        System.out.println("\"parser error\"");
      }
    } catch (LispParser.ParseException e) {
      System.out.println("\"parser error\"");
    }
  }

  // Program    ::= (Statement^* Expression)
  private static boolean isProgram(Expr expr) {
    if (!(expr instanceof ExprList)) {
      return false;
    }
    ExprList exprList = (ExprList) expr;
    if (exprList.isEmpty()) {
      return false;
    }
    for (int i = 0; i < exprList.size() - 1; i++) {
      if (!isStatement(exprList.get(i))) {
        return false;
      }
    }
    return isExpression(exprList.get(exprList.size() - 1));
  }

  // Statement  ::= (Variable = Expression)
  //                | (if0 Expression Block Block)
  //                | (while0 Expression Block)
  private static boolean isStatement(Expr expr) {

    if (!(expr instanceof ExprList)) {
      return false;
    }

    ExprList exprList = (ExprList) expr;

    if (exprList.size() == 3 && exprList.get(0) instanceof Atom && Objects.equals(exprList.get(0).toString(), "while0")) {
      return (isExpression(exprList.get(1)) && isBlock(exprList.get(2)));
    } else if (exprList.size() == 4 && exprList.get(0) instanceof Atom && Objects.equals(exprList.get(0).toString(), "if0")) {
      return (isExpression(exprList.get(1)) && isBlock(exprList.get(2)) && isBlock(exprList.get(3)));
    } else if (exprList.size() == 3 && exprList.get(1) instanceof Atom && Objects.equals(exprList.get(1).toString(), "=")) {
      // lhs rhs -> true if lhs is variable and rhs is expression
      return (isVariable(exprList.get(0)) && isExpression(exprList.get(2)));
    } else {
      return false;
    }
  }

  // Block      ::= Statement | (block Statement^+)
  private static boolean isBlock(Expr expr) {
    // Statement

    if (isStatement(expr)) {
      return true;
    }
    // (block Statement^+)
    if (!(expr instanceof ExprList)) {
      return false;
    }

    ExprList exprList = (ExprList) expr;
    if (exprList.size() < 2) {
      return false;
    }
    if (!(exprList.get(0) instanceof Atom) || !exprList.get(0).toString().equals("block")) {
      return false;
    }

    for (int i = 1; i < exprList.size(); i++) {
      if (!isStatement(exprList.get(i))) {
        return false;
      }
    }
    return true;
  }

  // Expression ::=| GoodNumber
  //               | Variable
  //               | (Variable + Variable)
  //               | (Variable / Variable)
  //               | (Variable == Variable)
  private static boolean isExpression(Expr expr) {
    // | GoodNumber
    if (isGoodNumber(expr)) {
      return true;
    }
    if (isVariable(expr)) {
      return true;
    }

    if (!(expr instanceof ExprList)) {
      return false;
    }
    // ( lhs operator rhs )
    ExprList exprList = (ExprList) expr;
    if (exprList.size() != 3) {
      return false;
    }
    // lhs rhs -> true if both are variables
    boolean lhsRhs = (isVariable(exprList.get(0)) && isVariable(exprList.get(2)));
    boolean isOperator = (isOperation(exprList.get(1)));
    return lhsRhs && isOperator;
  }

  private static boolean isOperation(Expr expr) {
    if (!(expr instanceof Atom)) {
      return false;
    }
    String s = expr.toString();
    HashSet<String> keywords = new HashSet<>(Arrays.asList("+", "/", "=="));
    return keywords.contains(s);
  }


  private static boolean isGoodNumber(Expr expr) {
    if (!(expr instanceof Atom)) {
      return false;
    }
    String s = expr.toString();

    try {
      double num = Double.parseDouble(s);
      boolean withinRange = num >= -1000.0 && num <= 1000.0;
      // "1.000001"
      if (!s.contains(".")) {
        return false;
      }
      return s.split("\\.", 2)[1].length() == 1;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  private static boolean isVariable(Expr expr) {
    if (expr instanceof Atom) {
      String s = expr.toString();
      // cant be
      return isVariable(s) && isNotKeyword(s);
    }
    return false;
  }

  private static boolean isNotKeyword(String s) {
    HashSet<String> keywords = new HashSet<>(Arrays.asList("block", "while0", "if0", "+", "=",
            "/", "=="));
    return !keywords.contains(s);
  }

  //  The set of Variables consists of all symbols, minus keywords

  /**
   * Regex matching for a name.
   * A name is a alphabetical (upper/lowercase possible) string which can be at
   * most 20 characters long.
   *
   * @param s the input from an expression.
   * @return true if the input is a name.
   */
  public static boolean isVariable(String s) {
    return s != null && s.matches("^[A-Za-z]{1,20}$");
  }
}
