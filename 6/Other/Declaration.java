public interface Declaration extends ASTNode{
  CESKState transition(CESKState cesk, GoodNumber goodNumber);
}
