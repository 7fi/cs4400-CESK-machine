public class FieldReference implements Expression{
  Variable lhs;
  Variable fieldName;

  // (Variable --> FieldName)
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
}
