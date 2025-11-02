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

  public void link(Map<iVariable,iVariable> module2Class, iVariable prefix) {
    ValidatorUtil.linkChildren(modules, module2Class, prefix);

    List<iVariable> importedModuleNames = new ArrayList<>();
    for (iImport imp : imports) importedModuleNames.add(((ImportNode)imp).moduleName);

    // build a map of OldClassName, NewClassName
    Map<iVariable, iVariable> renamedInScope = new HashMap<>();
    for (iVariable importModuleName : importedModuleNames) {

      // ModuleName, oldClassName(not renamed yet)
      for(Map.Entry<iVariable, iVariable> entry: module2Class.entrySet()){
        if(!entry.getKey().equals(importModuleName)){
          continue;
        }

        // Renames the class name to have the prefix
        iVariable newName = (iVariable) entry.getValue().deepCopy();
        newName.link(new HashMap<>(), entry.getKey());

        // Now its used as oldClassName, newClassName
        renamedInScope.put(entry.getValue(), newName);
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
