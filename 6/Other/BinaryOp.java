public abstract class BinaryOp implements Expression, StepThrough {
  Variable lhs;
  Variable rhs;
  BinaryOp(Variable lhs, Variable rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  public CESKState step(CESKState cesk) {
    cesk.control = this.evaluate(cesk);
    return cesk;
  }


  public abstract GoodNumber evaluate(CESKState csk);

}