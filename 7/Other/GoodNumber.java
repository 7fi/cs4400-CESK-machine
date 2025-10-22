public class GoodNumber implements Expression, StepThrough, Value {
  public double value;
  GoodNumber(double v) {
//    boolean withinRange = v >= -1000.0 && v <= 1000.0;
//
//    if (!withinRange) {
//      System.out.print("\"run-time2 error\"");
//      System.exit(1);
//    }

    this.value = v;
  }

  public String  toString() {
    return Double.toString(value);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public ASTNode deepCopy() {
    return new GoodNumber(this.value);
  }

  @Override
  public CESKState step(CESKState cesk) {
      if (xcesk.closureStatementsAreMt(cesk)
              && xcesk.closeureDeclerationsAreMt(cesk)
              && cesk.getCurrentClosure().finalExpression != null){
        // This should only be possible in the final state
//        System.err.println("Popping in good number");
//        cesk.kontinuation.pop();
        return cesk;
      }

      GoodNumber goodNumber = (GoodNumber) cesk.control;
      // DECLARATION LOGIC
      if (!xcesk.closeureDeclerationsAreMt(cesk)){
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
  public Expression incrementName() {
    return this;
  }
}