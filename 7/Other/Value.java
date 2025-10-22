public interface Value extends ASTNode{
  public boolean isGoodNumber();
  public boolean isObject();
  public CESKState step(CESKState cesk);
}
