import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
      equal = compareObjects(cesk, (ObjectInstance) lhs, (ObjectInstance) rhs,
              new HashSet<ObjPair>());
    }

    return equal ? new GoodNumber(0.0) : new GoodNumber(1.0);
  }

  private boolean compareGoodNums(GoodNumber lhs, GoodNumber rhs) {
    double epsilon = 0.0000000001;

    if (Math.abs(lhs.value - rhs.value) < epsilon){
      return true;
    } else {
      return false;
    }
  }

  private boolean compareObjects(CESKState cesk,
                                 ObjectInstance lhs,
                                 ObjectInstance rhs,
                                 Set<ObjPair> seen) {
    if (lhs == rhs) return true;
    ObjPair key = new ObjPair(lhs, rhs);
    if (seen.contains(key)) {
      return true;
    }
    seen.add(key);
    if(!lhs.className.equals(rhs.className)){
      return false;
    };

    Map<iVariable, Location> leftFields = lhs.fields;
    Map<iVariable, Location> rightFields = rhs.fields;
    if (leftFields.size() != rightFields.size()) {
      return false;
    }

    for(iVariable v : leftFields.keySet()){
      iValue leftVal = cesk.store.get(leftFields.get(v));
      iValue rightVal = cesk.store.get(rightFields.get(v));

      if(leftVal.isObject() && rightVal.isObject()){
        if (!compareObjects(cesk,(ObjectInstance) leftVal,(ObjectInstance)rightVal, seen)) {
          return false;
        }
      } else if (leftVal.isGoodNumber() && rightVal.isGoodNumber()){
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
  // identity-based pair for cycle guard
  private static final class ObjPair {
    final Object a, b;
    ObjPair(Object a, Object b) { this.a = a; this.b = b; }
    @Override public boolean equals(Object o) {
      if (!(o instanceof ObjPair)) return false;
      ObjPair p = (ObjPair) o; return p.a == a && p.b == b;
    }
    @Override public int hashCode() {
      return System.identityHashCode(a) * 31 + System.identityHashCode(b);
    }
  }
  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " == "+ this.rhs.toString() + ")";
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr){
    return Optional.of(new NumberTypeNode());
  }
}



