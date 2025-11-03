import java.util.ArrayList;
import java.util.List;

public class TypedSystemNode extends SystemNode {

  public TypedSystemNode(List<iModule> modules, List<iImport> imports, List<iDeclaration> declarations, List<iStatement> statements, iExpression finalExpression) {
    super(modules, imports, declarations, statements, finalExpression);
  }

  public iSystem transformToUntypedSystem(){
    //TODO implement this
    return null;
//    return super();
  }
}
