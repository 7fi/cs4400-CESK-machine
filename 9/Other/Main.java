import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) {
    TypedSystemNode wellFormedAST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    wellFormedAST.validate(new Environment(), vr);
    // this is end of the line for VR --> make a differnet type of vr
    if(!vr.ok()){
      String error = vr.getError();
      System.out.print(error);
      System.exit(1);
    }

    // Check types here
    if(wellFormedAST.typeCheck(new HashMap<>(), new HashMap<>()).isEmpty()){
     System.out.println("\"type error\"");
     System.exit(1);
    }

    SystemNode wfUntypedAST = (SystemNode) wellFormedAST.transformToUntypedSystem();

    Map<iVariable, iVariable> renamed = new HashMap<>();
    wellFormedAST.link(renamed, new VariableNode(""));

    iProgram programAST = (wellFormedAST).transformToProgram();
    programAST.validate(new Environment(), vr);

//    System.err.println(wfAST);
//    System.err.println("^ before --Linker-- after v");
//    System.err.println(programAST);

//    vr.printAllErrors();

     if (vr.ok()) {
      CESKState cesk = xcesk.load(programAST);
      xcesk.runCESK(cesk);
      xcesk.unload(cesk);
    } else {
      String error = vr.getError();
      System.out.print(error);
    }
  }
}
