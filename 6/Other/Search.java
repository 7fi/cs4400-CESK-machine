public class Search implements StepThrough, ASTNode {

  @Override
  public void validate(Environment env, ValidationResult vr) {
  }

  @Override
  public ASTNode deepCopy() {
    return new Search();
  }

  @Override
  public CESKState step(CESKState cesk) {
    return transitionSearchInControl(cesk);
  }

  // search dagger in control
  private static CESKState transitionSearchInControl(CESKState cesk){
    // search ends with a return expression
    if(cesk.kontinuation.isEmpty()){
      cesk.control = cesk.getCurrentClosure().finalExpression;
      return cesk;
    }

    if(!xcesk.closeureDeclerationsAreMt(cesk)){
      cesk.control = ((DeclarationNode) cesk.getCurrentClosure().declarations.get(0)).expression;
      return cesk;
    }

    if(xcesk.closureStatementsAreMt(cesk)){
      // Exhausted nested block
      if(cesk.getCurrentClosure().finalExpression == null){
        cesk.kontinuation.pop();
      } else {
        cesk.control = cesk.getCurrentClosure().finalExpression;
      }
      return cesk;
    }

    // Use dynamic dispatch
    // block, assignment, while0, if0
    cesk.getCurrentClosure().statements.get(0).searchTransition(cesk);
    return cesk;

  };
}
