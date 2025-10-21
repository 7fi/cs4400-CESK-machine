public class AssignmentNode implements Assignment {
  Variable lhs;
  Expression rhs;
  AssignmentNode(Variable lhs, Expression rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }

  @Override
  public ASTNode deepCopy() {
    return new AssignmentNode((Variable) lhs.deepCopy(), (Expression) rhs.deepCopy());
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.rhs;
  }

  @Override
  public CESKState transition(CESKState cesk, GoodNumber goodNumber) {
    cesk.storeVar((VariableNode) this.lhs, goodNumber);
    cesk.getCurrentClosure().statements.remove(0);
    cesk.control = new Search();
    return cesk;
  }
}