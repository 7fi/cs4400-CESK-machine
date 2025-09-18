public class While0 extends Statement {
  Expression condition;
  Block body;
  While0(Expression cond, Block body) {
    this.condition = cond;
    this.body = body;
  }
}