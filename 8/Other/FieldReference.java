import java.util.Map;

public class FieldReference implements iExpression, iStepThrough {
  iVariable lhs;
  iVariable fieldName;

  FieldReference(iVariable lhs, iVariable fieldName) {
    this.lhs = lhs;
    this.fieldName = fieldName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return new FieldReference((iVariable)this.lhs.deepCopy(), (iVariable)this.fieldName.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public CESKState step(CESKState cesk) {
    iValue o = cesk.evaluateVar(this.lhs);

    if (!o.isObject()) {
      System.out.print("\"run-time error\"");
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
  public iExpression incrementName() {
    return new FieldReference((iVariable) this.lhs.incrementName(), this.fieldName);
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " --> " + this.fieldName.toString() + ")";
  }

}
