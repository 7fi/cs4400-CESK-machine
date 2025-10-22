public class FieldAssignment extends AssignmentNode {
  Variable fieldName;

  // (Variable --> FieldName = Expression)
  public FieldAssignment(Variable lhs, Variable fieldName, Expression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }
}
