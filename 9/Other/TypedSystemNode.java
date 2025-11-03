import java.util.ArrayList;
import java.util.List;

public class TypedSystemNode extends SystemNode {

  public TypedSystemNode(List<iModule> modules, List<iImport> imports, List<iDeclaration> declarations, List<iStatement> statements, iExpression finalExpression) {
    super(modules, imports, declarations, statements, finalExpression);
  }

  public iSystem transformToUntypedSystem(){
    List<iModule> untypedModules = new ArrayList<>();
    for (iModule module : modules){
      untypedModules.add(((TypedModuleNode)module).transformToUntypedModule());
    }
    return new SystemNode(modules, imports, declarations, statements, finalExpression);
  }

  public boolean typeCheck(){
    return false;
  }
}
