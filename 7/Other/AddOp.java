public class AddOp extends BinaryOp{

  public AddOp(Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState csk) {
    Value rhs = csk.evaluateVar(this.rhs);
    Value lhs = csk.evaluateVar(this.lhs);
    if (!rhs.isGoodNumber() ||
            !lhs.isGoodNumber()) {
      System.out.print("\"run-time error\" add");
      System.exit(1);
    }
    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    return new GoodNumber(lhsGoodNumber.value + rhsGoodNumber.value);
  }

  @Override
  public ASTNode deepCopy() {
    return new AddOp((Variable) this.lhs.deepCopy(), (Variable) this.rhs.deepCopy());
  }

  @Override
  public Expression incrementName() {
    return new AddOp((Variable) this.lhs.incrementName(), (Variable) this.rhs.incrementName());
  }
}
