public abstract class BinaryOp implements Expression {
  Variable lhs;
  Variable rhs;
  BinaryOp(Variable lhs, Variable rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }

  public boolean isValid(Environment env) {
    return lhs.isValid(env) && rhs.isValid(env);
  }


  public abstract GoodNumber evaluate(CESKState csk);

}