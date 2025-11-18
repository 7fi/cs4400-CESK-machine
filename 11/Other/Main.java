import java.util.HashMap;

public class Main {
  /*
   * Order of Operations:
   * 1. parse and create well-formed ast
   * 2. Validate duplicate module names, undeclared import names, undeclared variables, class names, and duplicate class names, field names, or parameters
   * 3. Check type validity
   * 4. Transform to untyped System
   * 5. Link system to program
   * 6. Run CESK
   */
  public static void main(String[] args) {
    TypedSystemNode wellFormedAST = xparse.parse();
    TypedSystemNode wfAndValidAst = validate(wellFormedAST);
    TypedSystemNode typeCheckedAST = typeCheck(wfAndValidAst);
    SystemNode wfUntypedAST = typeCheckedAST.transformToUntypedSystem();
    SystemNode linkedAST = link(wfUntypedAST);
    iProgram programAST = linkedAST.transformToProgram();
    CESKState cesk = xcesk.load(programAST);
    xcesk.runCESK(cesk);
    xcesk.unload(cesk);

//    System.err.println(programAST);
  }

  private static TypedSystemNode validate(TypedSystemNode wellFormedAST){
    ValidationResult vr = new ValidationResult();
    wellFormedAST.validate(new Environment(), vr);

    if(!vr.ok()){
      String error = vr.getError();
      System.out.print(error);

//      vr.printAllErrors();

      System.exit(1);
    }

    return wellFormedAST;
  }

  private static TypedSystemNode typeCheck(TypedSystemNode validatedModAndImportAST) {
    TypeCheckResult tcr = new TypeCheckResult();
    validatedModAndImportAST.typeCheck(new HashMap<>(), new HashMap<>(), tcr);
    if (!tcr.ok()) {
      String error = tcr.getError();
      System.out.print(error);

//      tcr.printAllErrors();

      System.exit(1);
    }
    return validatedModAndImportAST;
  }

  private static SystemNode link(SystemNode wfUntypedAST) {
    wfUntypedAST.link(new HashMap<>(), new VariableNode(""));
    return wfUntypedAST;
  }
}
