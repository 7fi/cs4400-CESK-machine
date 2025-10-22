public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    AST.validate(new Environment(), vr);

    if (vr.ok()) {
      System.out.print("\"belongs\"");

//      CESKState cesk = xcesk.load((ProgramNode) AST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
    } else {
      System.out.print(vr.first().get());
    }
  }
}
