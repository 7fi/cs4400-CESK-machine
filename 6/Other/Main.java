public class Main {
  public static void main(String[] args) {
    Program AST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    AST.validate(new Environment(), vr);

    if (vr.ok()) {
      System.out.print("\"belongs\"");
    } else {
      String error = vr.getError();
      System.out.print(error);
    }
  }
}
