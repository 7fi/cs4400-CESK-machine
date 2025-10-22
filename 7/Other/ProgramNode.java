import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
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
    this.validateClasses(newEnv, vr);
    ValidatorUtil.validateChildren(declarations, newEnv, vr);
    ValidatorUtil.validateChildren(statements, newEnv, vr);
    this.finalExpression.validate(newEnv, vr);
  }

  private void validateClasses(Environment env, ValidationResult vr) {
    List<Variable> classNames = new ArrayList<>();
    for (Class c : classes) {
      classNames.add(((ClassNode) c).className);
    }

    if (ValidatorUtil.notAllUnique(classNames)) {
      vr.add("\"duplicate class name\"");
    } else {
      for (Class c : classes) {
        env.classes.put(((ClassNode) c).className, c);
      } 
    }

    ValidatorUtil.validateChildren(classes, env, vr);
  }
}