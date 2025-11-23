public interface iValue extends iASTNode{
  public boolean isGoodNumber();
  public boolean isObject();
  public CESKState step(CESKState cesk);
  public iValue conforms(iType type, CESKState cesk);
}
