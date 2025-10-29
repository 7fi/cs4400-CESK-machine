import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProgramNode implements iProgram {

  List<iClass> classes;
  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;

  ProgramNode(List<iClass> classes,List<iDeclaration> declarations,List<iStatement> statements,
              iExpression finalExpression) {
    this.classes = new ArrayList<>(classes);
    this.declarations = new ArrayList<>(declarations);
    this.statements =  new ArrayList<>(statements);
    this.finalExpression = finalExpression;
  }
  @Override
  public iASTNode deepCopy() {
    // not actually a true copy
    return new ProgramNode(this.classes, this.declarations, this.statements, this.finalExpression);
  }

  public void link(Map<iVariable,iVariable> renamed, iVariable prefix) {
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
    List<iVariable> classNames = new ArrayList<>();
    for (iClass c : classes) {
      classNames.add(((ClassNode) c).className);
    }

    if (ValidatorUtil.notAllUnique(classNames)) {
      vr.add(new ASTErrorNode(this,"\"duplicate class name\""));
    } else {
      for (iClass c : classes) {
        env.classes.put(((ClassNode) c).className, c);
      }
    }

    ValidatorUtil.validateChildren(classes, env, vr);
  }
}