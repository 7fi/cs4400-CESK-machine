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
      if(module instanceof TypedModuleNode){
        untypedModules.add(((TypedModuleNode)module).transformToUntypedModule());
      }else{
        untypedModules.add(module);
      }
    }
    return new SystemNode(untypedModules, imports, declarations, statements, finalExpression);
  }


  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {

    List<iModule> currentModules = new ArrayList<>();
    for(iModule module : modules){
      if(module instanceof TypedModuleNode typedModule){
        typedModule.typeCheckWithModules(currentModules, SClasses, TVar, tcr);
      }
      currentModules.add(module);
    }

    for (iImport importNode : imports){
      ((ImportNode) importNode).buildSClassesWithModules(modules, SClasses);
    }

    for(iDeclaration dec : this.declarations){
       dec.typeCheck(SClasses, TVar, tcr);
    }

    for(iStatement stmt : this.statements){
      stmt.typeCheck(SClasses, TVar, tcr);
    }

    Optional<iType> finalExpressionType = this.finalExpression.typeCheck(SClasses, TVar, tcr);

    if (finalExpressionType.isPresent() && finalExpressionType.get() instanceof NumberTypeNode) {
      return Optional.of(finalExpressionType.get());
    }
    tcr.add(new ASTErrorNode(this, "Final expression must return a number"));
    return Optional.empty();
  }
}
