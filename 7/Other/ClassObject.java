import java.util.List;
import java.util.Map;

public class ClassObject implements Value {
  public Variable className;
  public Map<Variable, Location> fields;

  public ClassObject(Variable className, Map<Variable, Location> fields) {
    this.className = className;
    this.fields = fields;
  }

  @Override
  public boolean isGoodNumber() {
    return false;
  }

  @Override
  public boolean isObject() {
    return true;
  }

  @Override
  public CESKState step(CESKState cesk) {
    if (xcesk.closureStatementsAreMt(cesk)
            && xcesk.closeureDeclerationsAreMt(cesk)
            && cesk.getCurrentClosure().finalExpression != null){
      // This should only be possible in the final state
//      System.err.println("Popping in class object");
//      cesk.kontinuation.pop();
      return cesk;
    }

    ClassObject classObject = (ClassObject) cesk.control;
    // DECLARATION LOGIC
    if (!xcesk.closeureDeclerationsAreMt(cesk)){
      return cesk.getCurrentClosure().declarations.get(0).transition(cesk, classObject);
    }

    // STATEMENT LOGIC
    return cesk.getCurrentClosure().statements.get(0).transition(cesk, classObject);
  }

  public void assignField(CESKState cesk, VariableNode field, Value val){
    if(!fields.containsKey(field)){
      System.out.print("\"run-time error\"doesnt contain field");
      System.exit(1);
    }

    Location fieldLocation = fields.get(field);
    cesk.store.put(fieldLocation, val);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    // not possible to validate a classobject, we know its well formed
  }

  @Override
  public ASTNode deepCopy() {
    return new ClassObject(this.className, this.fields);
  }
}
