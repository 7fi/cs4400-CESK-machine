import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TypedSystemNode extends SystemNode {

  public TypedSystemNode(List<iModule> modules, List<iImport> imports, List<iDeclaration> declarations, List<iStatement> statements, iExpression finalExpression) {
    super(modules, imports, declarations, statements, finalExpression);
  }

  public iSystem transformToUntypedSystem(){
    List<iModule> untypedModules = new ArrayList<>();
    for (iModule module : modules){
      untypedModules.add(((TypedModuleNode)module).transformToUntypedModule());
    }
    return new SystemNode(untypedModules, imports, declarations, statements, finalExpression);
  }


  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar) {

    List<iModule> currentModules = new ArrayList<>();
    for(iModule module : modules){
      if(((TypedModuleNode)module).typeCheckWithModules(currentModules, SClasses, TVar).isEmpty()){
        return Optional.empty();
      }
      currentModules.add(module);
    }

    for (iImport importNode : imports){
      if(((ImportNode) importNode).typeCheckWithMethods(modules, SClasses).isEmpty()){
        return Optional.empty();
      }
    }

    for(iDeclaration dec : this.declarations){
      if (dec.typeCheck(SClasses, TVar).isEmpty()){
        return Optional.empty();
      }
    }
    for(iStatement stmt : this.statements){
      if (stmt.typeCheck(SClasses, TVar).isEmpty()){
        return Optional.empty();
      }
    }

    return this.finalExpression.typeCheck(SClasses, TVar); // have to return something to indicate true
  }
}
