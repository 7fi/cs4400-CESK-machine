public class If0 implements Statement {
  Expression condition;
  Block thenBlock;
  Block elseBlock;
  If0(Expression cond, Block t, Block e) {
    this.condition = cond;
    this.thenBlock = t;
    this.elseBlock = e;
  }
}