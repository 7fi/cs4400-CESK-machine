public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    boolean programIsValid = AST.isValid(new Environment());
    if (programIsValid) {
      CESKState csk = xcesk.load((ProgramNode) AST);
      xcesk.runCSK(csk);
      xcesk.unload(csk);
    } else {
      System.out.print("\"undeclared variable error\"");
    }
  }
}
