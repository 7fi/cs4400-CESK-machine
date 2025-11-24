import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
    if (!cesk.closeureDeclerationsAreMt()) {
      cesk.control = ((DeclarationNode) cesk.getCurrentClosure().declarations.get(0)).expression;
      return cesk;
    }

    if (!cesk.closureStatementsAreMt()) {
      // Use dynamic dispatch
      // block, assignment, while0, if0, method call
      cesk.getCurrentClosure().statements.get(0).searchTransition(cesk);
      return cesk;
    }

    // blocks
    if (cesk.getCurrentClosure().finalExpression == null) {
      cesk.kontinuation.pop();
      return cesk;
    }

    // program
    if (cesk.kontinutationIsAtBase()) {
      cesk.control = cesk.getCurrentClosure().finalExpression;
      return cesk;
    }

    Closure methodClosure = cesk.getCurrentClosure();
    iExpression finalExpr = methodClosure.finalExpression;
    Closure twoUnder = cesk.kontinuation.get(cesk.kontinuation.size() - 2);
    if (twoUnder instanceof ProxyReturnClosure) {
      // Evaluate final expression normally
      cesk.control = finalExpr;

      // Mark that next iValue should conform
      cesk.kontinuation.pop();   // pop method body
      // IMPORTANT: leave ProxyReturnClosure on stack
      return cesk;
    }

    // method call: handle tail call
    // rename all variables in final expression
    iExpression finalExpression = cesk.getCurrentClosure().finalExpression;
    iExpression incrementedName = finalExpression.incrementName();
    cesk.control = incrementedName;

    // If coming out of method call, define all variables in larger scope
    Environment envLvlUp = cesk.kontinuation.get(cesk.kontinuation.size() - 2).environment;
    // rename variables to unique name in larger scope
    for (iVariable v : cesk.getEnvironment().variables.keySet()) {
      cesk.store.put(envLvlUp.put(new VariableNode("_" + v.toString())), cesk.evaluateVar(v));
    }
    cesk.kontinuation.pop();
    return cesk;
  }
}
