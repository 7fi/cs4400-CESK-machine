public class DivideOp extends BinaryOp {
  public DivideOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    if(csk.evaluateVar((VariableNode) this.rhs).value != 0){
      return new GoodNumber(csk.evaluateVar((VariableNode) this.lhs).value
              / csk.evaluateVar((VariableNode) this.rhs).value);
    } else { // divide by zero
      System.out.print("\"run-time error\"");
      System.exit(1);
      return null;
    }
  }

}
