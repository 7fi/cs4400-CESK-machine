import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TypedImportNode extends ImportNode {
  iShape shape;
  
  public TypedImportNode(iVariable moduleName, iShape shape) {
    super(moduleName);
    this.shape = shape;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    super.validate(env, vr);
    this.shape.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }
  @Override
  public boolean isTyped() {
    return true;
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    SClasses.put(((iModule)this.moduleName).getClassName(), this.shape);
    return Optional.of(new NumberTypeNode());
  }

  @Override
  public void buildSClassesWithModules(List<iModule> modules,  Map<iVariable, iShape> SClasses) {
    for(iModule module : modules){
      // add its own imported moduled, not all moduels regardless if they were imported
      if(module.getModuleName().equals((this).moduleName)){
        iVariable className = module.getClassName();
        iShape classShape = this.shape;
        SClasses.put(className, classShape);
      }
    }
  }

  @Override
  public String toString() {
    return "(timport " + moduleName + " " + shape + ")\n";
  }
}