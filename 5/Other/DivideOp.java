public class DivideOp extends BinaryOp {
  public DivideOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    if(csk.evaluateVar((VariableNode) this.rhs).value != 0){
      return new GoodNumber(csk.evaluateVar((VariableNode) this.lhs).value
              / csk.evaluateVar((VariableNode) this.rhs).value);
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
