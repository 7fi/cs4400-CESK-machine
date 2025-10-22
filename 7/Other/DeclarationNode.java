public class DeclarationNode implements Declaration {
  public Variable variable;
  public Expression expression;

  public DeclarationNode(Variable v, Expression e) {
    this.variable = v;
    this.expression = e;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    this.expression.validate(env, vr);
  }

  @Override
  public ASTNode deepCopy() {
    return new DeclarationNode((Variable) variable.deepCopy(), (Expression) expression.deepCopy());
  }

  @Override
  public CESKState transition(CESKState cesk, Value val) {
    Location envLocation = cesk.getEnvironment().put((VariableNode) this.variable);
    cesk.store.put(envLocation, val);
    cesk.control = new Search();
    cesk.getCurrentClosure().declarations.remove(0);
    return cesk;
  }
}