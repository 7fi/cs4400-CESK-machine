import java.util.List;

public class ProgramNode implements Program {
  List<Statement> statements;
  Expression finalExpression;

  ProgramNode(List<Statement> statements, Expression finalExpression) {
    this.statements = statements;
    this.finalExpression = finalExpression;
  }
}