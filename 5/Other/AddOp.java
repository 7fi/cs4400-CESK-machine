public class AddOp extends BinaryOp{

  public AddOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    return new GoodNumber(csk.evaluateVar((VariableNode) this.lhs).value + csk.evaluateVar((VariableNode) this.rhs).value);

  }

  @Override
  public ASTNode deepCopy() {
    return new AddOp((Variable) this.lhs.deepCopy(), (Variable) this.rhs.deepCopy());
  }
}
