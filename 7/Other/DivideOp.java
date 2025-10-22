public class DivideOp extends BinaryOp {
  public DivideOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {

    Value rhs = csk.evaluateVar(this.rhs);
    Value lhs = csk.evaluateVar(this.lhs);
    if (!rhs.isGoodNumber() || !lhs.isGoodNumber()) {
      System.out.print("\"run-time error\" divide");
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
      System.out.print("\"run-time error\" divide");
      System.exit(1);
      return null;
    }
  }

  @Override
  public ASTNode deepCopy() {
    return new DivideOp((Variable) this.lhs.deepCopy(), (Variable) this.rhs.deepCopy());
  }

  @Override
  public Expression incrementName() {
    return new DivideOp((Variable) this.lhs.incrementName(), (Variable) this.rhs.incrementName());
  }

}
