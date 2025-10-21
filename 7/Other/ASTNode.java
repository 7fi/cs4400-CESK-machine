public interface ASTNode {
  void validate(Environment env, ValidationResult vr);
  ASTNode deepCopy();
}
