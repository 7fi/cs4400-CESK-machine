import java.util.Map;

public class AddOp extends BinaryOp{

  public AddOp(iVariable lhs, iVariable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState cesk) {
    iValue rhs = cesk.evaluateVar(this.rhs);
    iValue lhs = cesk.evaluateVar(this.lhs);
    if (!rhs.isGoodNumber() ||
            !lhs.isGoodNumber()) {
      cesk.control = new ASTErrorNode(this, "Both sides of add operation must be a number");
      return new GoodNumber(-1);
    }
    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    return new GoodNumber(lhsGoodNumber.value + rhsGoodNumber.value);
  }

  @Override
  public iASTNode deepCopy() {
    return new AddOp((iVariable) this.lhs.deepCopy(), (iVariable) this.rhs.deepCopy());
  }


  @Override
  public iExpression incrementName() {
    return new AddOp((iVariable) this.lhs.incrementName(), (iVariable) this.rhs.incrementName());
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " + "+ this.rhs.toString() + ")";
  }
}
