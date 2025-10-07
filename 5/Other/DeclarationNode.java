public class DeclarationNode implements Declaration {
  public Variable variable;
  public Expression expression;

  public DeclarationNode(Variable v, Expression e) {
    this.variable = v;
    this.expression = e;
  }

  public boolean isValid(Environment env) {
    return this.expression.isValid(env);
  }

}