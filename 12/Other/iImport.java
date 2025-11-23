import java.util.List;
import java.util.Map;

public interface iImport extends iASTNode {

  void buildSClassesWithModules(List<iModule> modules,
                                        Map<iVariable, iShape> SClasses);
  boolean isTyped();

  iVariable getModuleName();
}
