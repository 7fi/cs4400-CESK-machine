public class xcesk {

  public static void runCESK(CESKState cesk){
    while (!cesk.isFinal()) {
      cesk = xcesk.transition(cesk);
    }
  }

  public static CESKState transition(CESKState cesk){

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
    }
    else if (cesk.control instanceof ObjectInstance){
//      System.out.print("\"object\"");
      throw new RuntimeException("tried to return object as final result");
    }
    else if (cesk.control instanceof ASTErrorNode e) {
      System.out.print("\"run-time error\"");
//      System.err.println(e);
    }
  }
}
