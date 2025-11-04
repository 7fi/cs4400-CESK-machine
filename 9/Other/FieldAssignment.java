import java.util.Map;
import java.util.Optional;

public class FieldAssignment extends AssignmentNode {
  iVariable fieldName;

  public FieldAssignment(iVariable lhs, iVariable fieldName, iExpression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar) {
    iType lhsShape = TVar.get(lhs);
    if (!(lhsShape instanceof ShapeNode lhsShapeNode)){
      return Optional.empty();
    }
    iType T_f = lhsShapeNode.getFieldType(this.fieldName);
    Optional<iType> T_exp = this.rhs.typeCheck(SClasses, TVar);

    if(T_f != null && T_f.equals(T_exp.get())){
      return Optional.of(T_f); // shouldn't ever use T
    } else{
      return Optional.empty();
    }
  }

  @Override
  public CESKState transition(CESKState cesk, iValue value) {

    if(!cesk.evaluateVar(this.lhs).isObject()){
      cesk.control = new ASTErrorNode(this, "expected an object to assign a field to");
      return cesk;
    }

    cesk.control = new Search();
    cesk.getCurrentClosure().statements.remove(0);

    ObjectInstance obj = (ObjectInstance) cesk.evaluateVar(this.lhs);
    obj.assignField(cesk, (VariableNode) this.fieldName, value);

    return cesk;
  }

  @Override
  public iASTNode deepCopy() {
    return new FieldAssignment((iVariable) lhs.deepCopy(), (iVariable) fieldName.deepCopy(),
            (iExpression) rhs.deepCopy());
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " --> " + this.fieldName.toString() + " = " + this.rhs.toString() + ")";
  }
}
