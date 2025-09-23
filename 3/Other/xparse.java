import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import jfkbits.Atom;
import jfkbits.ExprList;
import jfkbits.LispParser;
import jfkbits.LispParser.Expr;
import jfkbits.LispTokenizer;

public class xparse {
  public static Program parse() {
    try{
      String str = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
      LispTokenizer tzr = new LispTokenizer(str);
      LispParser parser = new LispParser(tzr);

      LispParser.Expr example = parser.parseExpr();

      Program AST = parseProgram(example);

      if (containsError(AST)) {
        System.out.print("\"parser error\"");
        System.exit(1);
      }
      return AST;

    } catch (IOException | LispParser.ParseException e) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }
//    return new ErrorNode("unable to parse", new Expr() {});
    return null;
  }

  private static boolean containsError(ASTNode node) {
    if (node instanceof ErrorNode) {
      return true;
    }
    if (node instanceof Program prog) {
      if (containsError(prog.finalExpression)) return true;
      for (Statement s : prog.statements) {
        if (containsError(s)) return true;
      }
    } else if (node instanceof Block block) {
      for (Statement s : block.statements) {
        if (containsError(s)) return true;
      }
    } else if (node instanceof If0 if0) {
      return containsError(if0.condition) ||
              containsError(if0.thenBlock) ||
              containsError(if0.elseBlock);
    } else if (node instanceof While0 wh) {
      return containsError(wh.condition) || containsError(wh.body);
    } else if (node instanceof Assignment asn) {
      return containsError(asn.lhs) || containsError(asn.rhs);
    } else if (node instanceof BinaryOp bin) {
      return containsError(bin.lhs) || containsError(bin.rhs);
    }
    // Variable, GoodNumber don’t contain subnodes
    return false;
  }


  // Program ::= (Statement^* Expression)
  private static Program parseProgram(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return new Program(List.of(), new ErrorNode("Program must be list", expr));
    }
    if (list.isEmpty()) {
      return new Program(List.of(), new ErrorNode("Empty program", expr));
    }

    List<Statement> statements = new ArrayList<>();
    for (int i = 0; i < list.size() - 1; i++) {
      statements.add(parseStatement(list.get(i)));
    }
    Expression finalExpr = parseExpression(list.get(list.size() - 1));
    return new Program(statements, finalExpr);
  }

  // Statement ::= (Variable = Expression)
  //             | (if0 Expression Block Block)
  //             | (while0 Expression Block)
  private static Statement parseStatement(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return new ErrorNode("Not a statement", expr);
    }

    if (list.size() == 3 && isAtom(list.get(0), "while0")) {
      return new While0(parseExpression(list.get(1)), parseBlock(list.get(2)));
    } else if (list.size() == 4 && isAtom(list.get(0), "if0")) {
      return new If0(
              parseExpression(list.get(1)),
              parseBlock(list.get(2)),
              parseBlock(list.get(3))
      );
    }
    // assignment: (var = expr)
    else if (list.size() == 3 && isAtom(list.get(1), "=")) {
      Expression lhs = parseVariable(list.get(0));
      Expression rhs = parseExpression(list.get(2));

      if (lhs instanceof Variable v) {
        return new Assignment(v, rhs);
      } else {
        return new ErrorNode("Assignment lhs must be a variable", list.get(0));
      }
    }

    return new ErrorNode("Invalid statement", expr);
  }

  // Block      ::= Statement | (block Statement^+)
  private static Block parseBlock(Expr expr) {
    // Case 1: A single statement
    Statement single = parseStatement(expr);
    if (!(single instanceof ErrorNode)) {
      return new Block(List.of(single));
    }

    // Case 2: (block Statement+)
    if (expr instanceof ExprList list) {
      if (list.size() >= 2 && list.get(0) instanceof Atom && "block".equals(list.get(0).toString())) {
        List<Statement> stmts = new ArrayList<>();
        for (int i = 1; i < list.size(); i++) {
          stmts.add(parseStatement(list.get(i)));
        }
        return new Block(stmts);
      }
    }

    // Case 3: Invalid block
    return new Block(List.of(new ErrorNode("Invalid block", expr)));
  }


  // Expression ::=| GoodNumber
  //               | Variable
  //               | (Variable + Variable)
  //               | (Variable / Variable)
  //               | (Variable == Variable)
  private static Expression parseExpression(Expr expr) {
    if (isGoodNumber(expr)) {
      return new GoodNumber(Double.parseDouble(expr.toString()));
    }
    if (isVariable(expr)) {
      return new Variable(expr.toString());
    }

    if (expr instanceof ExprList list && list.size() == 3) {
      if (list.get(1) instanceof Atom) {
        String op = list.get(1).toString();
        if (isOperation(op)) {
          Expression left = parseVariable(list.get(0));
          Expression right = parseVariable(list.get(2));
          if (left instanceof Variable l && right instanceof Variable r) {
            return new BinaryOp(op, l, r);
          } else {
            return new ErrorNode("Binary op requires variables", expr);
          }
        }
      }
    }

    return new ErrorNode("Invalid expression", expr);
  }

  private static boolean isOperation(String op) {
    HashSet<String> keywords = new HashSet<>(Arrays.asList("+", "/", "=="));
    return keywords.contains(op);
  }


  public static boolean isGoodNumber(Expr expr) {
    if (!(expr instanceof Atom)) {
      return false;
    }
    String s = expr.toString();

    try {
      double num = Double.parseDouble(s);
      boolean withinRange = num >= -1000.0 && num <= 1000.0;
      if (!s.contains(".")) {
        return false;
      }
      return withinRange && s.split("\\.", 2)[1].length() == 1;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  private static Expression parseVariable(Expr expr) {
    if (isVariable(expr)) {
      return new Variable(expr.toString());
    }
    return new ErrorNode("Invalid variable", expr);
  }

  private static boolean isVariable(Expr expr) {
    if (expr instanceof Atom) {
      String s = expr.toString();
      return isName(s) && isNotKeyword(s);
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
  public static boolean isName(String s) {
    return s != null && s.matches("^[A-Za-z]{1,20}$");
  }

  private static boolean isAtom(Expr expr, String s) {
    return expr instanceof Atom && expr.toString().equals(s);
  }
}
