import java.util.Map;
import java.util.Optional;

public class DivideOp extends BinaryOp {
  public DivideOp(iVariable lhs, iVariable rhs) {
    super(lhs, rhs);
  }

  public iValue evaluate(CESKState cesk) {

    iValue rhs = cesk.evaluateVar(this.rhs);
    iValue lhs = cesk.evaluateVar(this.lhs);
//    if (!rhs.isGoodNumber() || !lhs.isGoodNumber()) {
//      return new ASTErrorNode(this, "Both sides of divide operation must be a number");
//    }

    GoodNumber rhsGoodNumber = (GoodNumber) rhs;
    GoodNumber lhsGoodNumber = (GoodNumber) lhs;
    if(rhsGoodNumber.value != 0){
      double lhsVal = lhsGoodNumber.value;
      double rhsVal = rhsGoodNumber.value;
      double ans = lhsVal / rhsVal;

      return new GoodNumber(ans);
    } else { // divide by zero
      return  new ASTErrorNode(this, "tried to divide by 0");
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
