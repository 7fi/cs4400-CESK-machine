import java.util.HashMap;

public class Main {
  public static void main(String[] args) {
    TypedSystemNode wellFormedAST = xparse.parse();
    TypedSystemNode wfAndValidAst = validate(wellFormedAST);
    TypedSystemNode typeCheckedAST = typeCheck(wfAndValidAst);

    SystemNode wellformedUntypedAST = typeCheckedAST.transformToUntypedSystem();
    SystemNode linkedAST = link(wellformedUntypedAST);

//    System.err.println(linkedAST.modules);
    iProgram programAST = linkedAST.transformToProgram();
//    System.err.println(programAST);

    CESKState cesk = xcesk.load(programAST);
    xcesk.runCESK(cesk);
    xcesk.unload(cesk);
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
