public class xcesk {

  public static void runCESK(CESKState cesk){
    // limit for while loop
    int tickCount = Integer.MAX_VALUE;
//    int tickCount = 100;

    while (!cesk.isFinal() && tickCount > 0) {
      if (Integer.MAX_VALUE - tickCount < 60){
//        System.err.println(cesk.kontinuation.size());
//        System.err.println(cesk.getEnvironment());
      }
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
//    System.err.println("Control: " + cesk.control);
//    if(cesk.getCurrentClosure().statements.size() > 0){
//     System.err.println("next/current statement: " + cesk.getCurrentClosure().statements.get(0));
//    }

    return switch (cesk.control) {
      case Search s        -> s.step(cesk);
      case iValue v        -> v.step(cesk);
      case VariableNode v  -> v.step(cesk);
      case BinaryOp op     -> op.step(cesk);
      case ObjectConstructor cc -> cc.step(cesk);
      case IsA isa         -> isa.step(cesk);
      case FieldReference fr -> fr.step(cesk);
      case MethodCall mc   -> mc.step(cesk);
      default -> cesk;
    };
  }

  public static CESKState load(iProgram AST){
    return new CESKState((ProgramNode) AST);
  }

  public static void unload(CESKState cesk){
    if(cesk.control instanceof GoodNumber g){
      System.out.print(g.value);
    } else if (cesk.control instanceof ClassObject){
      System.out.print("\"object\"");
    } else {
      System.out.print("\"run-time error\"");
    }
  }
}
