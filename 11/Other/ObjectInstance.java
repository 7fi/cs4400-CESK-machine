import java.util.Map;
import java.util.Optional;

public class ObjectInstance implements iValue {
  public iVariable className;
  public Map<iVariable, Location> fields;

  public ObjectInstance(iVariable className, Map<iVariable, Location> fields) {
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
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public CESKState step(CESKState cesk) {
    if (cesk.closureStatementsAreMt()
            && cesk.closeureDeclerationsAreMt()
            && cesk.getCurrentClosure().finalExpression != null){
      // This should only be possible in the final state
//      System.err.println("Popping in class object");
//      cesk.kontinuation.pop();
      return cesk;
    }

    ObjectInstance objectInstance = (ObjectInstance) cesk.control;
    // DECLARATION LOGIC
    if (!cesk.closeureDeclerationsAreMt()){
      return cesk.getCurrentClosure().declarations.get(0).transition(cesk, objectInstance);
    }

    // STATEMENT LOGIC
    return cesk.getCurrentClosure().statements.get(0).transition(cesk, objectInstance);
  }

  public void assignField(CESKState cesk, VariableNode field, iValue val){
    if(!fields.containsKey(field)){
      cesk.control = new ASTErrorNode(this, "Field assignment field not found");
      return;
    }

    Location fieldLocation = fields.get(field);
    cesk.store.put(fieldLocation, val);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    // not possible to validate a classobject, we know its well formed
  }

  @Override
  public iASTNode deepCopy() {
    return new ObjectInstance(this.className, this.fields);
  }
}
