import java.util.Map;

public class CompareOp extends BinaryOp {
  public CompareOp (iVariable lhs, iVariable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState cesk) {

    iValue rhs = cesk.evaluateVar(this.rhs);
    iValue lhs = cesk.evaluateVar(this.lhs);

    boolean equal = false; // assume not structurally equal
    if((rhs.isGoodNumber() && lhs.isGoodNumber())){
      equal = compareGoodNums((GoodNumber) lhs, (GoodNumber) rhs);
    } else if(rhs.isObject() && lhs.isObject()){
      equal = compareObjects(cesk, (ClassObject) lhs, (ClassObject) rhs);
    }

    return equal ? new GoodNumber(0.0) : new GoodNumber(1.0);
  }

  private boolean compareGoodNums(GoodNumber lhs, GoodNumber rhs) {
    double epsilon = 0.0000000001;

    if(Math.abs(lhs.value - rhs.value) < epsilon){
      return true;
    } else {
      return false;
    }
  }

  private boolean compareObjects(CESKState cesk, ClassObject lhs, ClassObject rhs) {
    if(!lhs.className.equals(rhs.className)){
      return false;
    };

    Map<iVariable, Location> leftFields = lhs.fields;
    Map<iVariable, Location> rightFields = rhs.fields;
    if (leftFields.size() != rightFields.size()) {
      return false;
    }
    boolean equal = false;
    for(iVariable v : leftFields.keySet()){
      iValue leftVal = cesk.store.get(rightFields.get(v));
      iValue rightVal = cesk.store.get(rightFields.get(v));
      if(leftVal.isObject() && rightVal.isObject()){
        if (!compareObjects(cesk,(ClassObject) leftVal,(ClassObject)rightVal)) {
          return false;
        }
      } else if(leftVal.isGoodNumber() && rightVal.isGoodNumber()){
        if (!compareGoodNums((GoodNumber) leftVal, (GoodNumber) rightVal)) {
          return false;
        }
      } else { // not same type
        return false;
      }
    }
    return true;
  }

  @Override
  public iASTNode deepCopy() {
    return new  CompareOp((iVariable) lhs.deepCopy(), (VariableNode) rhs.deepCopy());
  }

  @Override
  public iExpression incrementName() {
    return new CompareOp((iVariable) this.lhs.incrementName(), (iVariable) this.rhs.incrementName());
  }
}
