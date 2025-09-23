public class Assignment extends Statement {
  Variable lhs;
  Expression rhs;
  Assignment(Variable lhs, Expression rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }
}