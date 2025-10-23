public interface iASTNode {
  void validate(Environment env, ValidationResult vr);
  iASTNode deepCopy();
}
