public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    boolean programIsValid = AST.isValid(new Environment());
    // TODO: duplicate class name, duplicate method, field, or parameter name, undeclared variable error
    if (programIsValid) {
      System.out.print("\"belongs\"");

//      CESKState cesk = xcesk.load((ProgramNode) AST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
    } else {
      System.out.print("\"undeclared variable error\"");
    }
  }
}
