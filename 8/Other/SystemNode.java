import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SystemNode implements iSystem{

  List<iModule> modules;
  List<iImport> imports;
  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;

  public SystemNode(List<iModule> modules, List<iImport> imports, List<iDeclaration> declarations,
                    List<iStatement> statements,  iExpression finalExpression) {
    this.modules = modules;
    this.imports = imports;
    this.declarations = declarations;
    this.statements = statements;
    this.finalExpression = finalExpression;
  }


  @Override
  public void validate(Environment env, ValidationResult vr) {
    Environment newEnv = new Environment(env);

    ValidatorUtil.validateChildren(modules, newEnv, vr);
    ValidatorUtil.validateChildren(imports, newEnv, vr);
    // link
    // program.validate

//    ValidatorUtil.validateChildren(declarations, newEnv, vr);
//    ValidatorUtil.validateChildren(statements, newEnv, vr);
//    this.finalExpression.validate(newEnv, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  public void link(Map<iVariable,iVariable> renamed, iVariable prefix) {
    ValidatorUtil.linkChildren(modules, renamed, prefix);
    ValidatorUtil.linkChildren(declarations, renamed, prefix);
    ValidatorUtil.linkChildren(statements, renamed, prefix);
    finalExpression.link(renamed, prefix);
  }

  public iProgram transformToProgram(){
    List<iClass> classes = new ArrayList<>();
    for(iModule m : modules){
      classes.add(((ModuleNode)m).classNode);
    }
    return new ProgramNode(classes, this.declarations,this.statements, this.finalExpression);
  }
}
