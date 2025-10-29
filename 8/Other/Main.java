import java.util.HashMap;
import java.util.Map;

public class Main {
  public static void main(String[] args) {
    iSystem AST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    AST.validate(new Environment(), vr);

    Map<iVariable, iVariable> renamed = new HashMap<>();
    AST.link(renamed, new VariableNode(""));
    iProgram programAST = ((SystemNode)AST).transformToProgram();
    programAST.validate(new Environment(), vr);

    if (vr.ok()) {
      System.out.println("belongs");
//      CESKState cesk = xcesk.load((ProgramNode) AST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
    } else {
      String error = vr.getError();
      System.out.print(error);
    }
  }
}
