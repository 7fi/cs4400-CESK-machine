public interface ASTNode {
  boolean isValid(Environment env);
  ASTNode deepCopy();
}
