import jfkbits.LispParser.Expr;

public class ErrorNode implements Expression, Statement, Variable, Program, Block, Declaration,
 Class, iMethod, ASTNode  {
  String message;
  Expr source;

  ErrorNode(String msg, Expr src) {
    this.message = msg; this.source = src;
  }
  public boolean isValid(Environment env) {
    // should never happen
    return true;
  }

  @Override
  public ASTNode deepCopy() {
    return new ErrorNode(this.message, this.source);
  }

  @Override
  public String toString() {
    return "ErrorNode(" + message + " at " + source + ")";
  }

  @Override
  public void searchTransition(CESKState cesk) {

  }

  @Override
  public CESKState transition(CESKState state, GoodNumber goodNumber) {
    return null;
  }
}