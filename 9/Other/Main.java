import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) {
    TypedSystemNode wfAST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    wfAST.validate(new Environment(), vr);

    // Check types here
    wfAST.typeCheck();

    SystemNode wfUntypedAST = (SystemNode) wfAST.transformToUntypedSystem();

//    Map<iVariable, iVariable> renamed = new HashMap<>();
//    wfAST.link(renamed, new VariableNode(""));

    iProgram programAST = (wfAST).transformToProgram();
    programAST.validate(new Environment(), vr);

//    System.err.println(wfAST);
//    System.err.println("^ before --Linker-- after v");
//    System.err.println(programAST);

//    vr.printAllErrors();

     if (vr.ok()) {
//      CESKState cesk = xcesk.load(programAST);
//      xcesk.runCESK(cesk);
//      xcesk.unload(cesk);
    } else {
      String error = vr.getError();
      System.out.print(error);
    }
  }
}
