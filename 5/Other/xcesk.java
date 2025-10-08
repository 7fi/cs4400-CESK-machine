import java.util.ArrayList;

public class xcesk {

  public static CESKState runCSK(CESKState cesk){
    // limit for while loop
    //Integer tickCount = Integer.MAX_VALUE;
    Integer tickCount = 5000;
    while (!cesk.isFinal() && tickCount > 0) {
      cesk = xcesk.transition(cesk);
      tickCount--;
    }
    if (tickCount == 0) {
      System.out.print("\"run-time out of ticks error\"");
      System.exit(1);
    }
    return cesk;
  }

  public static CESKState transition(CESKState cesk){
    if (cesk.control instanceof Search){
      return transitionSearchInControl(cesk);
    } else if (cesk.control instanceof GoodNumber) {
      return transitionNumberInControl(cesk);
    } else if (cesk.control instanceof VariableNode variable) {
      cesk.control = cesk.evaluateVar(variable);
    } else if (cesk.control instanceof BinaryOp op) {
      cesk.control = op.evaluate(cesk);
    }

    return cesk;
  }

  // search dagger in control
  private static CESKState transitionSearchInControl(CESKState cesk){
    // search ends with a return expression
    if(cesk.kontinuation.isEmpty()){
      cesk.control = cesk.getCurrentClosure().finalExpression;
      return cesk;
    }

    //
    if(!closeureDeclerationsAreMt(cesk)){
      cesk.control = ((DeclarationNode) cesk.getCurrentClosure().declarations.get(0)).expression;
      return cesk;
    }

    if(closureStatementsAreMt(cesk)){
      // Exhausted nested block
      if(cesk.getCurrentClosure().finalExpression == null){
        cesk.kontinuation.pop();
      } else {
        cesk.control = cesk.getCurrentClosure().finalExpression;
      }
      return cesk;
    }

    // Use dynamic dispatch
    cesk.getCurrentClosure().statements.get(0).searchTransition(cesk);
    return cesk;

  };

  private static CESKState transitionNumberInControl(CESKState cesk){
    if (closureStatementsAreMt(cesk)
    && closeureDeclerationsAreMt(cesk)
    && cesk.getCurrentClosure().finalExpression != null){
      // This should only be possible in the final state
      cesk.kontinuation.pop();
      return cesk;
    }

    GoodNumber goodNumber = (GoodNumber) cesk.control;
    // DECLARATION LOGIC
    if (!closeureDeclerationsAreMt(cesk)){
      return cesk.getCurrentClosure().declarations.get(0).transition(cesk, goodNumber);
    }

    // STATEMENT LOGIC
    return cesk.getCurrentClosure().statements.get(0).transition(cesk, goodNumber);
  }

  private static boolean closureStatementsAreMt(CESKState cesk) {
    return cesk.getCurrentClosure().statements.isEmpty();
  }

  private static boolean closeureDeclerationsAreMt(CESKState cesk) {
    return  cesk.getCurrentClosure().declarations.isEmpty();
  }

  public static CESKState load(ProgramNode AST){
    return new CESKState(AST);
  }

  public static void unload(CESKState cesk){
    if(cesk.isFinal() && cesk.control instanceof GoodNumber g){
      System.out.print(Double.toString(g.value));
    } else {
      System.out.print("\"run-time error\"");
    }
  }
}
