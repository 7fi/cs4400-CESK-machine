public class xcesk {

  public static void runCESK(CESKState cesk){
    // limit for while loop
    int tickCount = Integer.MAX_VALUE;
//    int tickCount = 500;

    while (!cesk.isFinal() && tickCount > 0) {
      cesk = xcesk.transition(cesk);
      tickCount--;
    }

    if (tickCount == 0) {
      System.out.print("\"run-time out of ticks error\"");
      System.exit(1);
    }
  }

  public static CESKState transition(CESKState cesk){
    // TODO: make this a match
      if (cesk.control instanceof Search s){
        return s.step(cesk);
      } else if (cesk.control instanceof GoodNumber gn) {
        return gn.step(cesk);
      } else if (cesk.control instanceof VariableNode variable) {
        return variable.step(cesk);
      } else if (cesk.control instanceof BinaryOp op) {
        return op.step(cesk);
      } else if (cesk.control instanceof ClassConstructor cc) {
        return cc.step(cesk);
      } else if (cesk.control instanceof IsA isa) {
        return isa.step(cesk);
      } else if (cesk.control instanceof FieldReference fr) {
        return fr.step(cesk);
      } else if (cesk.control instanceof MethodCall mc) {
        return mc.step(cesk);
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
    if(cesk.control instanceof GoodNumber g){
      System.out.print(Double.toString(g.value));
    } else if (cesk.control instanceof ClassNode c){
      System.out.print("\"object\"");
    } else {
      System.out.print("\"run-time error\"");
    }
  }
}
