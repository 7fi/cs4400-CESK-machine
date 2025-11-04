import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class While0 implements iStatement {
  public iExpression condition;
  public iBlock body;
  While0(iExpression cond, iBlock body) {
    this.condition = cond;
    this.body = body;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    this.condition.validate(env, vr);
    this.body.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return new While0((iExpression) this.condition.deepCopy(),(iBlock) body.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    this.condition.link(old2New, prefix);
    this.body.link(old2New, prefix);
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    Optional<iType> T = this.condition.typeCheck(SClasses, TVar, tcr);
    boolean bodyBranch = this.body.typeCheck(SClasses, TVar, tcr).isPresent();

    if (T.isPresent() && bodyBranch) {
      return T; // shouldn't ever use T
    } else {
      return Optional.empty();
    }
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.condition;
  }

  @Override
  public CESKState transition(CESKState cesk, iValue value) {
    if(!value.isGoodNumber()){
      cesk.control = new ASTErrorNode(this, "was not given a good number in case");
      return cesk;
    }

    GoodNumber goodNumber = (GoodNumber)value;

    cesk.control = new Search();
    if (Double.compare(goodNumber.value, 0.0) == 0){ // true
      // Add block to front of list
      List<iStatement> statements = new ArrayList<>();
      statements.add((iBlock) this.body.deepCopy());
      statements.addAll(cesk.getCurrentClosure().statements);
      cesk.getCurrentClosure().statements = statements;
    } else { // false
      cesk.getCurrentClosure().statements.remove(0);
    }
    return cesk;
  }

  @Override
  public String toString() {
    return "(while0 " + this.condition.toString() + " " + this.body.toString() + ")";
  }
}