import java.util.Map;
import java.util.Optional;

public class NumberTypeNode implements iType {

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar,  TypeCheckResult tcr) {
    return Optional.empty();
  }

  public String toString() {
    return "Number";
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof NumberTypeNode;
  }
}
