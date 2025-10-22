public interface Declaration extends ASTNode{
  CESKState transition(CESKState cesk, Value value);
}
