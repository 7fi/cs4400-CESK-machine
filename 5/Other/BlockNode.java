import java.util.List;


public class BlockNode implements Block {
  List<Declaration> declarations;
  List<Statement> statements;
  BlockNode(List<Declaration> declarations,List<Statement> stmts) {
    this.declarations = declarations;
    this.statements = stmts;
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
}