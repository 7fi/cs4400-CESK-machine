import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class BlockNode implements iBlock {
  List<iDeclaration> declarations;
  List<iStatement> statements;
  BlockNode(List<iDeclaration> declarations,List<iStatement> stmts) {
    this.declarations =  new ArrayList<>(declarations);
    this.statements = new ArrayList<>(stmts);
  }

  public void validate(Environment env, ValidationResult vr) {
    Environment newEnv = new Environment(env);
    ValidatorUtil.validateChildren(declarations, newEnv, vr);
    ValidatorUtil.validateChildren(statements, newEnv, vr);
  }

  @Override
  public iASTNode deepCopy() {
    List<iDeclaration> decCopies = new ArrayList<>(declarations.size());
    List<iStatement> stmtCopies = new ArrayList<>(statements.size());
    for (iDeclaration dec : declarations) {
      decCopies.add((iDeclaration) dec.deepCopy());
    }
    for (iStatement stmt : statements) {
      stmtCopies.add((iStatement) stmt.deepCopy());
    }
    return new BlockNode(decCopies, stmtCopies);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    ValidatorUtil.linkChildren(declarations, old2New, prefix);
    ValidatorUtil.linkChildren(statements, old2New, prefix);
  }

  @Override
  public void searchTransition(CESKState cesk) {
   // System.err.println("this block: " + this.toString());
    cesk.getCurrentClosure().statements.remove(0);
    cesk.kontinuation.push(new Closure(this, new Environment(cesk.getEnvironment())));
  }

  @Override
  public CESKState transition(CESKState cesk, iValue value) {
    return cesk;
  }

  @Override
  public String toString() {
//    if (this.declarations.isEmpty()) {
    //  return "declerations were empty";
  //  }
    StringBuilder sb = new StringBuilder();
    for (iDeclaration d : declarations) {
      DeclarationNode dd = (DeclarationNode) d;
     // System.err.println("adding " + dd.variable.toString());
      sb.append(d.toString());
    }
    return sb.toString()+
            this.statements.toString();
  }
}