import java.util.ArrayList;
import java.util.HashMap;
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

    List<iVariable> importedModuleNames = new ArrayList<>();
    for (iImport imp : imports) importedModuleNames.add(((ImportNode)imp).moduleName);

    Map<iVariable, iVariable> renamedInScope = new HashMap<>();
    for(Map.Entry<iVariable, iVariable> entry: renamed.entrySet()){
      iVariable classNamePrefix = new VariableNode(entry.getValue().toString().split("\\$")[0]);

      if(importedModuleNames.contains(classNamePrefix)){
        renamedInScope.put(entry.getKey(), entry.getValue());
      }
    }

    ValidatorUtil.linkChildren(declarations, renamedInScope, prefix);
    ValidatorUtil.linkChildren(statements, renamedInScope, prefix);
    finalExpression.link(renamedInScope, prefix);
  }

  public iProgram transformToProgram(){
    List<iClass> classes = new ArrayList<>();
    for(iModule m : modules){
      classes.add(((ModuleNode)m).classNode);
    }
    return new ProgramNode(classes, this.declarations,this.statements, this.finalExpression);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    for (iModule m : modules) sb.append(m.toString()).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    for (iDeclaration dec : declarations) sb.append(dec.toString()).append(" ");
    for (iStatement stmt: statements) sb.append(stmt.toString()).append(" ");
    sb.append(this.finalExpression.toString());
    sb.append(")");
    return sb.toString();
  }
}
