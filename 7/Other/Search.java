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

 //  search dagger in control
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
//      System.err.println("Final Expression only");

      // Exhausted nested block
      if(cesk.getCurrentClosure().finalExpression != null){
        // search ends with return expression (PITCH)
        cesk.control = cesk.getCurrentClosure().finalExpression;
//        System.err.println(cesk.kontinuation);

        // If coming out of method call, define all variables in larger scope
        if(cesk.kontinuation.size() > 1){
          Environment envLvlUp = cesk.kontinuation.get(cesk.kontinuation.size() -2).environment;
          // rename variables to unique name in larger scope
          for(Variable v : cesk.getEnvironment().variables.keySet()){
            cesk.store.put(envLvlUp.put(new VariableNode("_" + v.toString())), cesk.evaluateVar(v));
          }

          // rename all variables in final expression
          Expression finalExpression = cesk.getCurrentClosure().finalExpression;
          Expression incremnentedName = finalExpression.incrementName();
//          cesk.kontinuation.get(cesk.kontinuation.size() -2 ).finalExpression = incremnentedName;
          cesk.control = incremnentedName;
        }
      }


      if(cesk.kontinuation.size() > 1){
        cesk.kontinuation.pop();
      }
     // System.err.println(cesk.getEnvironment());
    //  System.err.println(cesk.store);
      return cesk;
    }

    // Use dynamic dispatch
    // block, assignment, while0, if0, method call
    cesk.getCurrentClosure().statements.get(0).searchTransition(cesk);
    return cesk;

  };

}
