import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) {

    /*
     * Order of Operations:
     * 1. parse and create well formed ast
     * 2. Validate duplicate module names, undeclared import names
     * 3. Check type validity
     * 4. Transform to untyped System
     * 5. Link system to program
     * 6. validate program for undeclared variables, class names, and duplicate class names, field names, or parameters
     *
     * Should be validating EVERYTHING on step 2 (and now we are)
     *
     */
    TypedSystemNode wellFormedAST = (TypedSystemNode) xparse.parse();

    ValidationResult vr = new ValidationResult();
    wellFormedAST.validate(new Environment(), vr);
    TypedSystemNode wfAndValidAst = wellFormedAST;

    if(!vr.ok()){
      String error = vr.getError();
      System.out.print(error);
      System.exit(1);
    }

    TypeCheckResult tcr = new TypeCheckResult();
    TypedSystemNode typeCheckedAST = typeCheck(tcr, wfAndValidAst);

    SystemNode wfUntypedAST = (SystemNode) typeCheckedAST.transformToUntypedSystem();

    wfUntypedAST.link(new HashMap<>(), new VariableNode(""));


    iProgram programAST = wfUntypedAST.transformToProgram();

//    System.err.println(wfAST);
//    System.err.println("^ before --Linker-- after v");
//    System.err.println(programAST);


     if (vr.ok()) {
      CESKState cesk = xcesk.load(programAST);
      xcesk.runCESK(cesk);
      xcesk.unload(cesk);
    } else {
      String error = vr.getError();
      System.out.print(error);
    }
  }

  private static TypedSystemNode typeCheck(TypeCheckResult tcr, TypedSystemNode validatedModAndImportAST) {
    validatedModAndImportAST.typeCheck(new HashMap<>(), new HashMap<>(), tcr);
    if (!tcr.ok()) {
      String error = tcr.getError();
      System.out.print(error);

      tcr.printAllErrors();

      System.exit(1);
    }
    return validatedModAndImportAST;
  }
}
