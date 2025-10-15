public class IsA implements Expression{

  Variable lhs;
  Variable className;
  public IsA(Variable lhs, Variable className){
    this.lhs = lhs;
    this.className = className;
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
