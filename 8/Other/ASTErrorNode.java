import jfkbits.Atom;
import jfkbits.LispParser;

public class ASTErrorNode extends ErrorNode {
  iASTNode nodeWhereErrorOccured;

  public ASTErrorNode(iASTNode nodeWhereErrorOccured, String message) {
    super(message, new Atom("dummy name to satisfy extension req"));
    this.nodeWhereErrorOccured = nodeWhereErrorOccured;
  }



}
