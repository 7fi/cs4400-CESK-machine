public class CompareOp extends BinaryOp {
  public CompareOp (Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {
    if(csk.evaluateVar((VariableNode) this.lhs).value == csk.evaluateVar((VariableNode) this.rhs).value){
      return new GoodNumber(0);
    } else {
      return new GoodNumber(1);
    }
  }
}
