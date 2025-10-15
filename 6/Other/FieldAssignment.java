public class FieldAssignment extends AssignmentNode {
  Variable fieldName;

  public FieldAssignment(Variable fieldName, Variable lhs, Expression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }

}
