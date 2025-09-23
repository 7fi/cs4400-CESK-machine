import java.util.List;

public class Block extends Statement implements ASTNode {
  List<Statement> statements;
  Block(List<Statement> stmts) {
    this.statements = stmts;
  }
}