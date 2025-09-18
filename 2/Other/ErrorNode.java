import jfkbits.LispParser.Expr;

public class ErrorNode extends Statement implements Expression {
  String message;
  Expr source;

  ErrorNode(String msg, Expr src) {
    this.message = msg; this.source = src;
  }

  @Override
  public String toString() {
    return "ErrorNode(" + message + " at " + source + ")";
  }
}