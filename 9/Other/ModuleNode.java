import java.util.*;

public class ModuleNode implements iModule{

  iVariable moduleName;
  List<iImport> imports;
  iClass classNode;

  public ModuleNode(iVariable moduleName, List<iImport> imports, iClass classNode){
    this.moduleName = moduleName;
    this.imports = imports;
    this.classNode = classNode;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(env.modules.containsKey(moduleName)){
      vr.add(new ASTErrorNode(this, "\"duplicate module name\""));
    } else {
      ValidatorUtil.validateChildren(imports, env, vr);
      env.modules.put(moduleName, this);
    }
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> globalRenamed, iVariable prefix) {
    List<iVariable> importedModuleNames = new ArrayList<>();
    for (iImport imp : imports) importedModuleNames.add(((ImportNode)imp).moduleName);

    // OldClassName, NewClassName
    Map<iVariable, iVariable> renamedInScope = new HashMap<>();
    for (iVariable importName : importedModuleNames) {

      // ModuleName, ClassName(not renamed yet)
      for(Map.Entry<iVariable, iVariable> entry: globalRenamed.entrySet()){
        if(!entry.getKey().equals(importName)){
          continue;
        }
        // Renames the class name to have the prefix
        iVariable newName = (iVariable) entry.getValue().deepCopy();
        newName.link(new HashMap<>(), entry.getKey());

        // Now its used as oldClassName, newClassName
        renamedInScope.put(entry.getValue(), newName);
      }
    }

    // Now its used as oldClassName, newClassName
    classNode.link(renamedInScope, this.moduleName);
    for(Map.Entry<iVariable, iVariable> entry: renamedInScope.entrySet()){
      iVariable moduleName = new VariableNode(entry.getValue().toString().split("\\$")[0]);
      iVariable oldClassName = entry.getKey();

      globalRenamed.put(moduleName, oldClassName);
    }
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(module ");
    sb.append(moduleName).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    sb.append(classNode.toString());
    sb.append(")\n");
    return sb.toString();
  }
}
