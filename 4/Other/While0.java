public class While0 implements Statement {
  public Expression condition;
  public Block body;
  While0(Expression cond, Block body) {
    this.condition = cond;
    this.body = body;
  }

  public boolean isValid(Environment env) {
    return this.condition.isValid(env) && this.body.isValid(env);
  }
}