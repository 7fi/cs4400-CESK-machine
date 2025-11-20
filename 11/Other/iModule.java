import java.util.List;
import java.util.Map;

public interface iModule extends iASTNode {
  public iVariable getModuleName();
  public iVariable getClassName();
  public ClassNode getClassNode();
  public boolean isTyped();
  public TypedModuleNode assignShape(iVariable newName,iShape shape);
  public List<iModule> synthesizeModule(Map<iVariable, iVariable> module2Class, List<iModule> modules);
}
