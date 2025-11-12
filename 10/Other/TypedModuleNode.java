import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TypedModuleNode extends ModuleNode {

  public iShape shape;
  public TypedModuleNode(iVariable moduleName, List<iImport> imports, iClass classNode, iShape shape) {
    super(moduleName, imports, classNode);
    this.shape = shape;
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(tmodule ");
    sb.append(moduleName).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    sb.append(classNode.toString());
    sb.append(shape.toString());
    sb.append(")\n");
    return sb.toString();
  }

  public iModule transformToUntypedModule() {
    return new ModuleNode(moduleName, imports, classNode);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    super.validate(env, vr);
    this.shape.validate(env, vr);
    Map<iVariable, iShape> moduleShapeMap = new HashMap<iVariable, iShape>();

    for (iImport i : imports){
      //A tmodule must import modules via a timport specification.
      if(!(i instanceof TypedImportNode typedImportNode)){
        vr.add(new ASTErrorNode(this, "\"bad import\""));
        continue;
      }

      // A tmodule may not import the same module using two different Shapes.
      if(moduleShapeMap.containsKey(typedImportNode.moduleName)
              && !moduleShapeMap.get(typedImportNode.moduleName).equals(typedImportNode.shape)){
        vr.add(new ASTErrorNode(this, "\"bad import\""));
        continue;
      }
      moduleShapeMap.put(typedImportNode.moduleName, typedImportNode.shape);

      // A tmodule may not import a tmodule using a timport specification.
      if(env.modules.get(typedImportNode.moduleName) instanceof TypedModuleNode){
        vr.add(new ASTErrorNode(this, "\"bad import\""));
        continue;
      }
    }
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  public void typeCheckWithModules(List<iModule> modules,
                                              Map<iVariable, iShape> SClasses,
                                              Map<iVariable, iType> TVar, TypeCheckResult tcr) {

    for (iImport importNode : imports){
      ((ImportNode) importNode).buildSClassesWithModules(modules, SClasses);
    }

    SClasses.put(((ClassNode)this.classNode).className, this.shape);
    this.classNode.typeCheck(SClasses, TVar, tcr);
  }
}
