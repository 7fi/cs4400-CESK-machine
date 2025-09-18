public class BinaryOp implements Expression {
  String operator;
  Variable lhs;
  Variable rhs;
  BinaryOp(String op, Variable lhs, Variable rhs) {
    this.operator = op;
    this.lhs = lhs;
    this.rhs = rhs;
  }
}