import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ImportNode implements iImport {

  iVariable moduleName;

  public ImportNode(iVariable moduleName) {
    this.moduleName = moduleName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(!env.modules.containsKey(moduleName)) {
      vr.add(new ASTErrorNode(this, "\"undeclared variable error\""));
    }
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public void buildSClassesWithModules(List<iModule> modules,  Map<iVariable, iShape> SClasses) {
    for(iModule module : modules){
      // add its own imported moduled, not all moduels regardless if they were imported
      if(!module.getModuleName().equals(moduleName)){
        continue;
      }

      if(module instanceof TypedModuleNode typedModuleNode){
        iVariable className = typedModuleNode.getClassName();
        iShape classShape = typedModuleNode.shape;
        SClasses.put(className, classShape);
      }
    }
  }

  @Override
  public boolean isTyped() {
    return false;
  }

  @Override
  public iVariable getModuleName() {
    return this.moduleName;
  }

  @Override
  public String toString() {
    return "(import " + moduleName + ")\n";
  }
}
