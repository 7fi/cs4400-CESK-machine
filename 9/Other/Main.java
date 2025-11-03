import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) {
    iSystem AST = xparse.parse();

//    ValidationResult vr = new ValidationResult();
//    AST.validate(new Environment(), vr);
//
//    Map<iVariable, iVariable> renamed = new HashMap<>();
//    AST.link(renamed, new VariableNode(""));
//
//    iProgram programAST = ((SystemNode)AST).transformToProgram();
//    programAST.validate(new Environment(), vr);

    System.err.println(AST);
//    System.err.println("^ before --Linker-- after v");
//    System.err.println(programAST);
//    for(ErrorNode error: vr.errors) {
//      System.err.println(error.toString());
//    }

//     if (vr.ok()) {
//      CESKState cesk = xcesk.load(programAST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
//    } else {
//      String error = vr.getError();
//      System.out.print(error);
//    }
  }
}
