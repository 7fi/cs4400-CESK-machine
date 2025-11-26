import java.util.Map;
import java.util.Optional;

public class Search implements iStepThrough, iASTNode {

  @Override
  public void validate(Environment env, ValidationResult vr) {
  }

  @Override
  public iASTNode deepCopy() {
    return new Search();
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
    return transitionSearchInControl(cesk);
  }

  // search dagger in control
  private static CESKState transitionSearchInControl(CESKState cesk) {
    // set control to declerations
    if (!cesk.closeureDeclerationsAreMt()) {
      cesk.control = ((DeclarationNode) cesk.getCurrentClosure().declarations.get(0)).expression;
      return cesk;
    }

    // set control on statements
    if (!cesk.closureStatementsAreMt()) {
      cesk.getCurrentClosure().statements.get(0).searchTransition(cesk);
      return cesk;
    }

    // blocks
    if (cesk.getCurrentClosure().finalExpression == null && !(cesk.getCurrentClosure() instanceof ProxyReturnType)) {
      cesk.kontinuation.pop();
      return cesk;
    }

    // program
    if (cesk.kontinutationIsAtBase()) {
      cesk.control = cesk.getCurrentClosure().finalExpression;
      return cesk;
    }

    return transitionPITCH(cesk);
  }

  private static CESKState transitionPITCH(CESKState cesk) {
    Closure methodClosure = cesk.getCurrentClosure();
    iExpression finalExpr = methodClosure.finalExpression;
    Closure twoUnder = cesk.kontinuation.get(cesk.kontinuation.size() - 2);
    if (twoUnder instanceof ProxyReturnType prx) {
      cesk.control = finalExpr;
      cesk.kontinuation.pop();   // pop method body but leave rangeT on stack
      return cesk;
    }

    // method call: handle tail call
    // rename all variables in final expression
    iExpression finalExpression = cesk.getCurrentClosure().finalExpression;
    cesk.control = finalExpression.incrementName();

    // If coming out of method call, define all variables in larger scope
    Environment envLvlUp = twoUnder.environment;
    // rename variables to unique name in larger scope
    for (iVariable v : cesk.getEnvironment().variables.keySet()) {
      cesk.store.put(envLvlUp.put(new VariableNode("_" + v.toString())), cesk.evaluateVar(v));
    }
    cesk.kontinuation.pop();
    return cesk;
  }
}
