import java.util.ArrayList;
import java.util.List;

public class ProgramNode implements Program {

  List<Class> classes;
  List<Declaration> declarations;
  List<Statement> statements;
  Expression finalExpression;

  ProgramNode(List<Class> classes,List<Declaration> declarations,List<Statement> statements,
               Expression finalExpression) {
    this.classes = new ArrayList<>(classes);
    this.declarations = new ArrayList<>(declarations);
    this.statements =  new ArrayList<>(statements);
    this.finalExpression = finalExpression;
  }
  @Override
  public ASTNode deepCopy() {
    // not actually a true copy
    return new ProgramNode(this.classes, this.declarations, this.statements, this.finalExpression);
  }

  public boolean isValid(Environment env) {

    Environment newEnv = env;
  // def x 1000 def y (x+x)
    for (Declaration dec : declarations) {
      if(!dec.isValid(newEnv)){
        return false;
      }
      newEnv = new Environment(newEnv, List.of(((DeclarationNode) dec).variable));
    }
  // good ordering
    // ((def x 1.0)
    //  (def y x)
    //  y)
    // bad ordering
    // ((def y x)
    //  (def x 1.0)
    //  y)

    for (Statement stmt : statements) {
      if(!stmt.isValid(newEnv)){
        return false;
      }
    }


    return this.finalExpression.isValid(newEnv);
  }
}