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
    return null;
  }
}
