import java.util.ArrayList;
import java.util.List;

public class If0 implements Statement {
  Expression condition;
  Block thenBlock;
  Block elseBlock;
  If0(Expression cond, Block t, Block e) {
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
  public ASTNode deepCopy() {
    return new If0((Expression) this.condition.deepCopy(), (Block) this.thenBlock.deepCopy(), (Block) this.elseBlock.deepCopy());
  }

  @Override
  public void searchTransition(CESKState cesk) {
    cesk.control = this.condition;
  }

  @Override
  public CESKState transition(CESKState cesk, Value value) {
    if(!value.isGoodNumber()){
      System.out.println("\"run-time error\" if");
      System.exit(1);
    }

    GoodNumber gn = (GoodNumber)value;

    cesk.control = new Search();

    List<Statement> statements = new ArrayList<>();
    cesk.getCurrentClosure().statements.remove(0); // remove if branch

    if(gn.value == 0){ // true
      statements.add(this.thenBlock);
    }else { // false
      statements.add(this.elseBlock);
    }

    statements.addAll(cesk.getCurrentClosure().statements);

    cesk.getCurrentClosure().statements = statements;

    return cesk;
  }
}