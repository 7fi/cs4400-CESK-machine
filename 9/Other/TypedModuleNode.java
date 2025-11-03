import java.util.List;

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
}
