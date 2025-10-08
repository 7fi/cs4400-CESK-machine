public class CompareOp extends BinaryOp {
  public CompareOp (Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {
    double epsilon = 0.0000000001;

    if(Math.abs(csk.evaluateVar((VariableNode) this.lhs).value - csk.evaluateVar((VariableNode) this.rhs).value) < epsilon){
      return new GoodNumber(0);
    } else {
      return new GoodNumber(1);
    }
  }

  @Override
  public ASTNode deepCopy() {
    return new  CompareOp((Variable) lhs.deepCopy(), (VariableNode) rhs.deepCopy());
  }
}
