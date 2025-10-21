public class FieldReference implements Expression, StepThrough {
  Variable lhs;
  Variable fieldName;

  FieldReference(Variable lhs, Variable fieldName) {
    this.lhs = lhs;
    this.fieldName = fieldName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public CESKState step(CESKState cesk) {
    Value o = cesk.evaluateVar(this.lhs);
    if (!o.isObject()) {
      // run time error
      System.out.print("\"run-time error\"");
      System.exit(1);
    }
    ClassObject co = (ClassObject) o;
    if (!co.fields.containsKey(this.fieldName)) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }
    cesk.control = cesk.store.get(co.fields.get(this.fieldName));

    return cesk;
  }
}
