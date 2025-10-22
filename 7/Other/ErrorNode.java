import jfkbits.LispParser.Expr;

public class ErrorNode implements Expression, Statement, Variable, Program, Block, Declaration,
 Class, iMethod, ASTNode  {
  String message;
  Expr source;

  ErrorNode(String msg, Expr src) {
    this.message = msg; this.source = src;
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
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
  public CESKState transition(CESKState cesk, Value value) {
    return null;
  }


  @Override
  public Expression incrementName() {
    return this;
  }
}