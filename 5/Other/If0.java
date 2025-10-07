public class If0 implements Statement {
  Expression condition;
  Block thenBlock;
  Block elseBlock;
  If0(Expression cond, Block t, Block e) {
    this.condition = cond;
    this.thenBlock = t;
    this.elseBlock = e;
  }
  public boolean isValid(Environment env) {
    return this.condition.isValid(env) && this.thenBlock.isValid(env) && this.elseBlock.isValid(env);
  }
}