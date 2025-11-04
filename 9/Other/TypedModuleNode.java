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
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar) {
    return Optional.empty();
  }

  public Optional<iType> typeCheckWithModules(List<iModule> modules,
                                              Map<iVariable, iShape> SClasses,
                                              Map<iVariable, iType> TVar) {

    for (iImport importNode : imports){
      ((ImportNode) importNode).typeCheckWithMethods(modules, SClasses);
    }
    SClasses.put(((ClassNode)this.classNode).className, this.shape);
    if (this.classNode.typeCheck(SClasses, TVar).isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(new NumberTypeNode());
  }
}
