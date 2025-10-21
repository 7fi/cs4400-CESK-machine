import java.util.ArrayList;
import java.util.List;


public class BlockNode implements Block {
  List<Declaration> declarations;
  List<Statement> statements;
  BlockNode(List<Declaration> declarations,List<Statement> stmts) {
    this.declarations =  new ArrayList<>(declarations);
    this.statements = new ArrayList<>(stmts);
  }

  public void validate(Environment env, ValidationResult vr) {
    Environment newEnv = new Environment(env);

    for (Declaration dec : declarations) {
      dec.validate(newEnv, vr);

      newEnv.variables.put(((DeclarationNode) dec).variable, new Location());
    }

    for (Statement stmt : statements) {
      stmt.validate(newEnv, vr);
    }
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
    cesk.kontinuation.push(new Closure(this, new Environment(cesk.getEnvironment())));
  }

  @Override
  public CESKState transition(CESKState cesk, GoodNumber goodNumber) {
    return cesk;
  }

  @Override
  public String toString() {
    return this.statements.toString() +  declarations.toString();
  }
}