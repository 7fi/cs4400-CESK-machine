public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    boolean programIsValid = AST.isValid(new Environment());
    if (programIsValid) {
      CESKState csk = xcesk.load((ProgramNode) AST);
      xcesk.runCESK(csk);
      xcesk.unload(csk);
    } else {
      System.out.print("\"undeclared 33variable error\"");
    }
  }
}
