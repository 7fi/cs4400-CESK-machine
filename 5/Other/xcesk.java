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
    if (cesk.control instanceof StepThrough s) {
      return s.step(cesk);
    }
    return cesk;
  }

  public static boolean closureStatementsAreMt(CESKState cesk) {
    return cesk.getCurrentClosure().statements.isEmpty();
  }

  public static boolean closeureDeclerationsAreMt(CESKState cesk) {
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
