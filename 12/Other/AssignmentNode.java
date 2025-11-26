import java.util.Map;
import java.util.Optional;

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
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    iType T_lhs = TVar.get(lhs);
    Optional<iType> T_rhs = this.rhs.typeCheck(SClasses, TVar, tcr);
    if(T_rhs.isEmpty()) {
      return Optional.empty();
    }

    if(T_lhs == null){
      tcr.add(new ASTErrorNode(this, "lhs type unknown"));
      return Optional.empty();
    }

    if (!T_lhs.equals(T_rhs.get())) {
      tcr.add(new ASTErrorNode(this, "Assignment type mismatch between lhs and rhs"));
      return Optional.empty();
    }

    return Optional.of(T_lhs); // T_lhs shouldn't even be used
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  // Usages as determined by the transition table:

  // Section: Blocks and Declarations/ Objects: Field Mutation Statement
  // Subsection(s): search ends a field assignment
  //                search ends with the rhs of a declaration
  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.rhs;
  }

  // Usages as determined by the transition table:

  // Section: Blocks and Declarations
  // Subsection(s): value found for the right-hand side of an assignment
  @Override
  public CESKState transition(CESKState cesk) {
    iValue value = (iValue) cesk.control;
    cesk.storeVar((VariableNode) this.lhs, value);
    cesk.getCurrentClosure().statements.remove(0);
    cesk.control = new Search();
    return cesk;
  }

  @Override
  public String toString() {
    return "( " + this.lhs.toString() + " = " + this.rhs.toString() + ")";
  }


}