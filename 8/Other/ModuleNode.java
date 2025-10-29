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

    Map<iVariable, iVariable> renamedInScope = new HashMap<>();
    for(Map.Entry<iVariable, iVariable> entry: globalRenamed.entrySet()){
      String renamedClassName = entry.getValue().toString();
      iVariable moduleNamePrefixOfClass = new VariableNode(renamedClassName.split("\\$")[0]);

      if(importedModuleNames.contains(moduleNamePrefixOfClass)){
        renamedInScope.put(entry.getKey(), entry.getValue());
      }
    }

    classNode.link(renamedInScope, this.moduleName);
    globalRenamed.putAll(renamedInScope);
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
