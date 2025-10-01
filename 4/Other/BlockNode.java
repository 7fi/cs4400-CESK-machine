import java.util.List;

public class BlockNode implements Block {
  List<Statement> statements;
  BlockNode(List<Statement> stmts) {
    this.statements = stmts;
  }
}