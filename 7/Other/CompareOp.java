import java.util.Map;

public class CompareOp extends BinaryOp {
  public CompareOp (Variable lhs, Variable rhs) {
    super(lhs, rhs);
  }

  public GoodNumber evaluate(CESKState cesk) {

    Value rhs = cesk.evaluateVar(this.rhs);
    Value lhs = cesk.evaluateVar(this.lhs);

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

    Map<Variable, Location> leftFields = lhs.fields;
    Map<Variable, Location> rightFields = rhs.fields;
    if (leftFields.size() != rightFields.size()) {
      return false;
    }
    boolean equal = false;
    for(Variable v : leftFields.keySet()){
      Value leftVal = cesk.store.get(rightFields.get(v));
      Value rightVal = cesk.store.get(rightFields.get(v));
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
  public ASTNode deepCopy() {
    return new  CompareOp((Variable) lhs.deepCopy(), (VariableNode) rhs.deepCopy());
  }

  @Override
  public Expression incrementName() {
    return new CompareOp((Variable) this.lhs.incrementName(), (Variable) this.rhs.incrementName());
  }
}
