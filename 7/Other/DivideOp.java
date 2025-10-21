public class DivideOp extends BinaryOp {
  public DivideOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    Value rhs = csk.evaluateVar(this.rhs);
    Value lhs = csk.evaluateVar(this.rhs);
    if (!rhs.isGoodNumber() || !lhs.isGoodNumber()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }

    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    if(rhsGoodNumber.value != 0){
      double lhsVal = lhsGoodNumber.value;
      double rhsVal = rhsGoodNumber.value;
      double ans = lhsVal / rhsVal;

      return new GoodNumber(ans);
    } else { // divide by zero
      System.out.print("\"run-time error\"");
      System.exit(1);
      return null;
    }
  }

  @Override
  public ASTNode deepCopy() {
    return new DivideOp((Variable) this.lhs.deepCopy(), (Variable) this.rhs.deepCopy());
  }

}
