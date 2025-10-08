public class Search implements ASTNode {

  public boolean isValid(Environment env) {
    return false;
  }

  @Override
  public ASTNode deepCopy() {
    return new Search();
  }
}
