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
    if (!env.containsClass(this.className)) {
      vr.add("\"undeclared variable error\"");
    }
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
      System.out.print("\"run-time error\"");
      System.exit(1);
    }
    ClassObject co = (ClassObject) lhs;
    if(co.className.equals(this.className)){
      cesk.control = new GoodNumber(0.0);
    } else {
      cesk.control = new GoodNumber(1.0);
    }
    return cesk;
  }
}
