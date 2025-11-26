import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class If0 implements iStatement {
  iExpression condition;
  iBlock thenBlock;
  iBlock elseBlock;
  If0(iExpression cond, iBlock t, iBlock e) {
    this.condition = cond;
    this.thenBlock = t;
    this.elseBlock = e;
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
    this.condition.validate(env, vr);
    this.thenBlock.validate(env, vr);
    this.elseBlock.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return new If0((iExpression) this.condition.deepCopy(), (iBlock) this.thenBlock.deepCopy(),
            (iBlock) this.elseBlock.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    this.condition.link(old2New, prefix);
    this.thenBlock.link(old2New, prefix);
    this.elseBlock.link(old2New, prefix);
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    // Note: did not call .isPresent to match spec exactly
    Optional<iType> T = this.condition.typeCheck(SClasses, TVar, tcr);
    boolean thenBranch = this.thenBlock.typeCheck(SClasses, TVar, tcr).isPresent();
    boolean elseBranch = this.elseBlock.typeCheck(SClasses,TVar, tcr).isPresent();
    if (T.isPresent() && thenBranch && elseBranch) {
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
  public CESKState transition(CESKState cesk) {
    iValue value = (iValue) cesk.control;

    cesk.control = new Search();

    List<iStatement> statements = new ArrayList<>();
    cesk.getCurrentClosure().statements.remove(0); // remove if branch

    if(!value.isGoodNumber()){
      statements.add(this.elseBlock);

    } else {
      GoodNumber gn = (GoodNumber) value;

      if(gn.value == 0){ // true
        statements.add(this.thenBlock);
      } else { // false
        statements.add(this.elseBlock);
      }
    }

    statements.addAll(cesk.getCurrentClosure().statements);

    cesk.getCurrentClosure().statements = statements;

    return cesk;
  }

  @Override
  public String toString() {
    return "(if0 " + this.condition.toString() + " " + this.thenBlock.toString() + " " + this.elseBlock.toString() + ")";
  }
}