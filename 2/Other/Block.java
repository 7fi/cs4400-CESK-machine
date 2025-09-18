import java.util.List;

public class Block implements ASTNode {
  List<Statement> statements;
  Block(List<Statement> stmts) {
    this.statements = stmts;
  }
}