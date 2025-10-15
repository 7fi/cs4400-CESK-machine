public class AccessField implements Expression{
  Variable lhs;
  Variable fieldName;

  AccessField(Variable lhs, Variable fieldName) {
    this.lhs = lhs;
    this.fieldName = fieldName;
  }

  @Override
  public boolean isValid(Environment env) {
    return false;
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }
}
