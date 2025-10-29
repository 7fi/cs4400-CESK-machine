import java.util.Map;

public class AssignmentNode implements iAssignment {
  iVariable lhs;
  iExpression rhs;
  AssignmentNode(iVariable lhs, iExpression rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }



  @Override
  public iASTNode deepCopy() {
    return new AssignmentNode((iVariable) lhs.deepCopy(), (iExpression) rhs.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    this.rhs.link(old2New, prefix);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.rhs;
  }

  @Override
  public CESKState transition(CESKState cesk, iValue value) {
    //System.err.println("env before" + cesk.getEnvironment().toString());
    cesk.storeVar((VariableNode) this.lhs, value);
    cesk.getCurrentClosure().statements.remove(0);
  //  System.err.println("env after " + cesk.getEnvironment().toString());
    cesk.control = new Search();
    return cesk;
  }

  @Override
  public String toString() {
    return "( " + this.lhs.toString() + " = " + this.rhs.toString() + ")";
  }
}