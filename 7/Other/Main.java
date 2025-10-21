public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    ValidationResult validationResult = new ValidationResult();
    AST.validate(new Environment(), validationResult);

    if (!validationResult.ok()) {
      System.out.print(validationResult.first().get());
      System.exit(1);
    }
//  System.out.print("\"belongs\"");


    CESKState cesk = xcesk.load((ProgramNode) AST);
    xcesk.runCESK(cesk);
    xcesk.unload(cesk);
  }
}
