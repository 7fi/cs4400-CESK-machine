import java.util.ArrayList;
import java.util.List;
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
  public CESKState step(CESKState cesk) {
    return transitionSearchInControl(cesk);
  }

  // search dagger in control
  private static CESKState transitionSearchInControl(CESKState cesk) {
    // search ends with a return expression
    if (cesk.kontinuation.isEmpty()) {
      cesk.control = cesk.getCurrentClosure().finalExpression;
      return cesk;
    }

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

    // method call: handle tail call
    // rename all variables in final expression
    iExpression finalExpression = cesk.getCurrentClosure().finalExpression;
    iExpression incrementedName = finalExpression.incrementName();
    cesk.control = incrementedName;

    // If coming out of method call, define all variables in larger scope
    Environment envLvlUp = cesk.kontinuation.get(cesk.kontinuation.size() -2).environment;
    // rename variables to unique name in larger scope
    for (iVariable v : cesk.getEnvironment().variables.keySet()) {
      cesk.store.put(envLvlUp.put(new VariableNode("_" + v.toString())), cesk.evaluateVar(v));
    }
    https://code-with-me.global.jetbrains.com/Y8m0w-ic3MAVhN_uFJhBUQ
    cesk.kontinuation.pop();
    return cesk;
  }
}
