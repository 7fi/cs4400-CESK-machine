package jfkbits;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import jfkbits.LispParser.Expr;
import jfkbits.LispParser.ParseException;


public class xcount {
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
      //  error handling: print 0
      // System.out.println("Error: " + e.getMessage());
      System.out.println("\"0\"");
      return;
    }

    //  one Example
    LispTokenizer tzr = new LispTokenizer(sb.toString());
    LispParser parser = new LispParser(tzr);

    try {
      Expr example = parser.parseExpr();

      // Count Names
      int count = countNames(example);
      System.out.print("\"" + count + "\"");
    } catch (ParseException e) {
      System.out.print("\"0\"");
    }
  }

  /**
   * Recursivley parses an expression to determine the amount of names within
   * an expresstion, aka Example.
   *
   * An Example can be either a:
   * Name (non empty sequence of at most 20 letters)
   * Number  (decimal number between -1000.0 and +1000.0, at most in the 10ths)
   * Sequennce of space seperate examples wrapped in a ( _ )
   *
   * @param expr a possibilty nested number of examples.
   * @return the amount of examples inside this expression which are a name.
   */
  public static int countNames(Expr expr) {
    if (expr instanceof ExprList) {
      int sum = 0;
      for (Expr e : (ExprList) expr) {
        sum += countNames(e);
      }
      return sum;
    } else if (expr instanceof Atom) {
      String s = ((Atom) expr).toString();

      if (isName(s)) {
        return 1;
      }
      // Input is guaranteed to be a valid Example, so the rest are Numbers.
      return 0;
    } else {
      // Shouldn’t happen for the allowed "Example" universe.
      return 0;
    }
  }

  /**
   * Regex matching for a name.
   * A name is a alphabetical (upper/lowecase possible) string which can be at
   * most 20 characters long.
   * @param s the input from an expression.
   * @return true if the input is a name.
   */
  public static boolean isName(String s) {

    return s != null && s.matches("^[A-Za-z]{1,20}$");
  }
}