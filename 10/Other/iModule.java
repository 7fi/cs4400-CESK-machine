public interface iModule extends iASTNode {
  public iVariable getModuleName();
  public iVariable getClassName();
  public ClassNode getClassNode();
  public boolean isTyped();
}
