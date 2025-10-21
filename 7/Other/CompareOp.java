public class CompareOp extends BinaryOp {
  public CompareOp (Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {
    double epsilon = 0.0000000001;
    Value rhs = csk.evaluateVar(this.rhs);
    Value lhs = csk.evaluateVar(this.lhs);
    if (!rhs.isGoodNumber() || !lhs.isGoodNumber()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }
    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    if(Math.abs(lhsGoodNumber.value - rhsGoodNumber.value) < epsilon){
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
