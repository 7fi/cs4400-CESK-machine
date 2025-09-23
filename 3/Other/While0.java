public class While0 extends Statement {
  public Expression condition;
  public Block body;
  While0(Expression cond, Block body) {
    this.condition = cond;
    this.body = body;
  }
}