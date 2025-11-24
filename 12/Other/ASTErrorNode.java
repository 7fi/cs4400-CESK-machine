import jfkbits.Atom;
import jfkbits.LispParser;

public class ASTErrorNode extends ErrorNode {
  iASTNode nodeWhereErrorOccured;

  public ASTErrorNode(iASTNode nodeWhereErrorOccured, String message) {
    super(message, new Atom(""));
    this.nodeWhereErrorOccured = nodeWhereErrorOccured;
  }

  @Override
  public String toString() {
    return "ErrorNode(" + message + " at " + nodeWhereErrorOccured + ")";
  }
}