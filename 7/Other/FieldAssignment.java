public class FieldAssignment extends AssignmentNode {
  Variable fieldName;

  public FieldAssignment(Variable lhs, Variable fieldName, Expression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }

  @Override
  public CESKState transition(CESKState cesk, Value value) {

    if(!cesk.evaluateVar(this.lhs).isObject()){
      System.out.print("\"run-time error\" field assignment");
      System.exit(1);
    }

    cesk.control = new Search();
    cesk.getCurrentClosure().statements.remove(0);

    ClassObject obj = (ClassObject) cesk.evaluateVar(this.lhs);
    obj.assignField(cesk, (VariableNode) this.fieldName, value);

    return cesk;
  }
}
