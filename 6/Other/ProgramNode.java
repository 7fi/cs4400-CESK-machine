import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

  @Override
  public void validate(Environment env, ValidationResult vr) {

    Environment newEnv = new Environment(env);
  // def x 1000 def y (x+x)

    for (Class ourClass : classes){
      ourClass.validate(newEnv, vr);
      newEnv.classNames.add(((ClassNode) ourClass).className);
    }

    for (Declaration dec : declarations) {
        dec.validate(newEnv, vr);
      newEnv.variables.put(((DeclarationNode) dec).variable, new Location());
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
      stmt.validate(newEnv, vr);
    }


    this.finalExpression.validate(newEnv, vr);
  }
}