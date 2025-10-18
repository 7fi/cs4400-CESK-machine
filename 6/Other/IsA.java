public class IsA implements Expression{

  Variable lhs;
  Variable className;
  public IsA(Variable lhs, Variable className){
    this.lhs = lhs;
    this.className = className;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    if(!env.classNames.contains(this.className)){
      System.err.println(this.toString());
    }
    if (!env.classNames.contains(this.className)) {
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
}
