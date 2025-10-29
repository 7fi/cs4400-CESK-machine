import java.util.Map;

public abstract class BinaryOp implements iExpression, iStepThrough {
  iVariable lhs;
  iVariable rhs;
  BinaryOp(iVariable lhs, iVariable rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  public CESKState step(CESKState cesk) {
    cesk.control = this.evaluate(cesk);
    return cesk;
  }


  public abstract GoodNumber evaluate(CESKState csk);

}