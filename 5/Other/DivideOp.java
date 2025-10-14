public class DivideOp extends BinaryOp {
  public DivideOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    if(csk.evaluateVar((VariableNode) this.rhs).value != 0){
      double lhs = csk.evaluateVar((VariableNode) this.lhs).value;
     // System.err.println(lhs);
      double rhs = csk.evaluateVar((VariableNode) this.rhs).value;
      // System.err.println(rhs);
      double ans = lhs / rhs;

      return new GoodNumber(ans);
    } else { // divide by zero
      System.out.print("\"run-time error1\"");
      System.exit(1);
      return null;
    }
  }

  @Override
  public ASTNode deepCopy() {
    return new DivideOp((Variable) this.lhs.deepCopy(), (Variable) this.rhs.deepCopy());
  }

}
