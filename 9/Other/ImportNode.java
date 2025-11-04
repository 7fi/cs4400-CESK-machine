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
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar) {
    return Optional.empty();
  }

  public Optional<iType> typeCheckWithMethods(List<iModule> modules,
                                              Map<iVariable, iShape> SClasses) {
    for(iModule module : modules){
      if(((ModuleNode)module).moduleName.equals((this).moduleName)){
        SClasses.put(((ClassNode)((TypedModuleNode)module).classNode).className,
                ((TypedModuleNode)module).shape);
      }
    }
    return Optional.of(new NumberTypeNode());
  }

  @Override
  public String toString() {
    return "(import " + moduleName + ")\n";
  }
}
