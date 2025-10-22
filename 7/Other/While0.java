import java.util.ArrayList;
import java.util.List;

public class While0 implements Statement {
  public Expression condition;
  public Block body;
  While0(Expression cond, Block body) {
    this.condition = cond;
    this.body = body;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    this.condition.validate(env, vr);
    this.body.validate(env, vr);
  }

  @Override
  public ASTNode deepCopy() {
    return new While0((Expression) this.condition.deepCopy(),(Block) body.deepCopy());
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.condition;
  }

  @Override
  public CESKState transition(CESKState cesk, Value value) {
    if(!value.isGoodNumber()){
      System.out.println("\"run-time 56error\"");
      System.exit(1);
    }

    GoodNumber goodNumber = (GoodNumber)value;

    cesk.control = new Search();
    if (Double.compare(goodNumber.value, 0.0) == 0){ // true
      // Add block to front of list
      List<Statement> statements = new ArrayList<>();
      statements.add((Block) this.body.deepCopy());
      statements.addAll(cesk.getCurrentClosure().statements);
      cesk.getCurrentClosure().statements = statements;
    } else { // false
      cesk.getCurrentClosure().statements.remove(0);
    }
    return cesk;
  }
}