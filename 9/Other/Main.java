import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
  public static void main(String[] args) {
    TypedSystemNode wellFormedAST = xparse.parse();

    ValidationResult vr = new ValidationResult();
    TypedSystemNode validatedModAndImportAST = duplicateModuleAndUndeclaredImportsValidation(vr, wellFormedAST);

    TypeCheckResult tcr = new TypeCheckResult();
    TypedSystemNode typeCheckedAST = typeCheck(tcr, validatedModAndImportAST);

    SystemNode wfUntypedAST = (SystemNode) typeCheckedAST.transformToUntypedSystem();

    wfUntypedAST.link(new HashMap<>(), new VariableNode(""));

    iProgram programAST = wfUntypedAST.transformToProgram();

    // Validate for the rest (undeclared variables, duplicate classes, fields, or methods)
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


  private static TypedSystemNode duplicateModuleAndUndeclaredImportsValidation( ValidationResult vr, TypedSystemNode wellFormedAST) {
    wellFormedAST.validate(new Environment(), vr);
    if(!vr.ok()){
      String error = vr.getError();
      System.out.print(error);
      System.exit(1);
    }
    return wellFormedAST;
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
