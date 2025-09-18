import java.util.List;

public class Program implements ASTNode {
  List<Statement> statements;
  Expression finalExpression;

  Program(List<Statement> statements, Expression finalExpression) {
    this.statements = statements;
    this.finalExpression = finalExpression;
  }
}