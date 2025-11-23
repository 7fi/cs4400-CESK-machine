import java.util.Map;
import java.util.Optional;

public interface iASTNode {
  void validate(Environment env, ValidationResult vr);

  iASTNode deepCopy();

  void link(Map<iVariable, iVariable> old2New, iVariable prefix);

  Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr);
}