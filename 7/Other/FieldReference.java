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
      System.out.print("\"run-time error\" field reference");
      System.exit(1);
    }

    ClassObject co = (ClassObject) o;
   // System.err.print(cesk.getEnvironment().toString());
    if (!co.fields.containsKey(this.fieldName)) {
     // System.err.println("fields:" + co.fields);
     //System.out.print("\"run-time error\"" + this.lhs + co.className + "-->" + fieldName);
      System.out.print("\"run-time error\"");

      System.exit(1);
    }
    cesk.control = cesk.store.get(co.fields.get(this.fieldName));

    return cesk;
  }

  @Override
  public Expression incrementName() {
    return new FieldReference((Variable) this.lhs.incrementName(), this.fieldName);
  }

  @Override
  public String toString() {
    return this.lhs.toString() + "-->" + this.fieldName.toString();
  }
}
