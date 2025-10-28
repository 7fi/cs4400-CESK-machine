public class Main {
  public static void main(String[] args) {
    iSystem AST = xparse.parse();

//    ValidationResult vr = new ValidationResult();
//    AST.validate(new Environment(), vr);
//
//    if (vr.ok()) {
//      CESKState cesk = xcesk.load((ProgramNode) AST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
//    } else {
//      String error = vr.getError();
//      System.out.print(error);
//    }
  }
}
