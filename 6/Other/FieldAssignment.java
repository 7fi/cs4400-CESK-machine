public class FieldAssignment extends AssignmentNode {
  Variable fieldName;

  public FieldAssignment(Variable lhs, Variable fieldName, Expression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }
}
