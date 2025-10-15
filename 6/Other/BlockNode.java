import java.util.ArrayList;
import java.util.List;


public class BlockNode implements Block {
  List<Declaration> declarations;
  List<Statement> statements;
  BlockNode(List<Declaration> declarations,List<Statement> stmts) {
    this.declarations =  new ArrayList<>(declarations);
    this.statements = new ArrayList<>(stmts);
  }

  public boolean isValid(Environment env) {
    Environment newEnv = env;

    for (Declaration dec : declarations) {
      if (!dec.isValid(newEnv)) {
        return false;
      }
      newEnv = new Environment(newEnv, List.of(((DeclarationNode) dec).variable));
    }

    for (Statement stmt : statements) {
      if (!stmt.isValid(newEnv)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public ASTNode deepCopy() {
    List<Declaration> decCopies = new ArrayList<>(declarations.size());
    List<Statement> stmtCopies = new ArrayList<>(statements.size());
    for (Declaration dec : declarations) {
      decCopies.add((Declaration) dec.deepCopy());
    }
    for (Statement stmt : statements) {
      stmtCopies.add((Statement) stmt.deepCopy());
    }
    return new BlockNode(decCopies, stmtCopies);
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.getCurrentClosure().statements.remove(0);
    cesk.kontinuation.push(new Closure(this, new Environment(cesk.getEnvironment(), new ArrayList<>() )));
  }

  @Override
  public CESKState transition(CESKState cesk, GoodNumber goodNumber) {
    return cesk;
  }
}