public class DivideOp extends BinaryOp {
  public DivideOp(iVariable lhs, iVariable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    iValue rhs = csk.evaluateVar(this.rhs);
    iValue lhs = csk.evaluateVar(this.lhs);
    if (!rhs.isGoodNumber() || !lhs.isGoodNumber()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }

    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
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
  public iASTNode deepCopy() {
    return new DivideOp((iVariable) this.lhs.deepCopy(), (iVariable) this.rhs.deepCopy());
  }

  @Override
  public iExpression incrementName() {
    return new DivideOp((iVariable) this.lhs.incrementName(), (iVariable) this.rhs.incrementName());
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " / "+ this.rhs.toString() + ")";
  }
}
