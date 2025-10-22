public class IsA implements Expression,StepThrough {

  Variable lhs;
  Variable className;
  public IsA(Variable lhs, Variable className){
    this.lhs = lhs;
    this.className = className;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
  }

  @Override
  public String toString() {
    return this.className.toString();
  }
  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public CESKState step(CESKState cesk) {
    Value lhs = cesk.evaluateVar(this.lhs);
    if (!lhs.isObject()){
      cesk.control = new GoodNumber(1.0);
      return cesk;
    }
    ClassObject co = (ClassObject) lhs;
    if(co.className.equals(this.className)){
      cesk.control = new GoodNumber(0.0);
    } else {
      cesk.control = new GoodNumber(1.0);
    }
    return cesk;
  }

  @Override
  public Expression incrementName() {
    return new IsA((Variable) this.lhs.incrementName(), (Variable) this.className);
  }
}
