public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    boolean programIsValid = validityChecker.ASTisValid(AST);
    if (programIsValid) {
      System.out.print("\"belongs\"");
    } else {
      System.out.print("\"undeclared variable error\"");
    }

//    CSKState csk = xcsk.load((ProgramNode) AST);
//    xcsk.runCSK(csk);
//    xcsk.unload(csk);
  }
}
