import java.util.Map;
import java.util.Optional;

public class DeclarationNode implements iDeclaration {
  public iVariable variable;
  public iExpression expression;

  public DeclarationNode(iVariable v, iExpression e) {
    this.variable = v;
    this.expression = e;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    this.expression.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return new DeclarationNode((iVariable) variable.deepCopy(),
            (iExpression) expression.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    this.expression.link(old2New, prefix);
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    Optional<iType> T_exp = this.expression.typeCheck(SClasses, TVar, tcr);
    if (T_exp.isEmpty()) {
      return Optional.empty();
    }
    TVar.put(this.variable, T_exp.get());
    return T_exp;
  }

  @Override
public CESKState transition(CESKState cesk) {
    iValue val = (iValue) cesk.control;
    Location envLocation = cesk.getEnvironment().put((VariableNode) this.variable);
    cesk.store.put(envLocation, val);
    cesk.control = new Search();
    cesk.getCurrentClosure().declarations.remove(0);
    return cesk;
  }

  @Override
  public String toString() {
    return "(def " + this.variable.toString() + " " + this.expression.toString() + ")\n";
  }
}