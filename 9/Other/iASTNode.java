import java.util.Map;

public interface iASTNode {
  void validate(Environment env, ValidationResult vr);
  iASTNode deepCopy();

  void link(Map<iVariable, iVariable> old2New, iVariable prefix);
}
