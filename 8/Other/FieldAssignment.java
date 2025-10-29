import java.util.Map;

public class FieldAssignment extends AssignmentNode {
  iVariable fieldName;

  public FieldAssignment(iVariable lhs, iVariable fieldName, iExpression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }


  @Override
  public CESKState transition(CESKState cesk, iValue value) {

    if(!cesk.evaluateVar(this.lhs).isObject()){
      cesk.control = new ASTErrorNode(this, "expected an object to assign a field to");
      return cesk;
    }

    cesk.control = new Search();
    cesk.getCurrentClosure().statements.remove(0);

    ClassObject obj = (ClassObject) cesk.evaluateVar(this.lhs);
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
