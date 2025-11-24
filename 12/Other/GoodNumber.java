import java.util.Map;
import java.util.Optional;

public class GoodNumber implements iExpression, iStepThrough, iValue {
  public double value;
  GoodNumber(double v) {

    this.value = v;
  }

  @Override
  public iValue conforms(iType type, CESKState cesk) {
    if(!(type instanceof NumberTypeNode)){
      return new ASTErrorNode(this, "GoodNumber does not match the expected type: " + type.toString());
    } else {
      return this;
    }
  }

  public String  toString() {
    return Double.toString(value);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public iASTNode deepCopy() {
    return new GoodNumber(this.value);
  }

  @Override
  public CESKState step(CESKState cesk) {
    if(cesk.getCurrentClosure() instanceof ProxyReturnClosure prxcls){
      iValue conformed = this.conforms(prxcls.returnType, cesk);
      cesk.kontinuation.pop();
      cesk.control = conformed;
      return cesk;
    }

    if (cesk.closureStatementsAreMt()
              && cesk.closeureDeclerationsAreMt()
              && cesk.getCurrentClosure().finalExpression != null){
        // This should only be possible in the final state
//        System.err.println("Popping in good number");
//        cesk.kontinuation.pop();
        return cesk;
      }

      GoodNumber goodNumber = (GoodNumber) cesk.control;
      // DECLARATION LOGIC
      if (!cesk.closeureDeclerationsAreMt()){
        return cesk.getCurrentClosure().declarations.get(0).transition(cesk, goodNumber);
      }

      // STATEMENT LOGIC
      return cesk.getCurrentClosure().statements.get(0).transition(cesk, goodNumber);
    }

  @Override
  public boolean isGoodNumber() {
    return true;
  }

  @Override
  public boolean isObject() {
    return false;
  }

  @Override
  public iExpression incrementName() {
    return this;
  }

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr){
    return Optional.of(new NumberTypeNode());
  }

}