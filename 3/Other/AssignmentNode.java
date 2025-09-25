public class AssignmentNode implements Assignment {
  Variable lhs;
  Expression rhs;
  AssignmentNode(Variable lhs, Expression rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }
}