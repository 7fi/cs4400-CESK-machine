import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ValidationResult {
  private final List<ASTErrorNode> errors = new ArrayList<>();
  public void add(ASTErrorNode errorNode) {
    errors.add(errorNode);
  }
  public boolean ok() {
    return errors.isEmpty();
  }
  public String getError() {
    return errors.isEmpty() ? "" : errors.getFirst().message + errors.getFirst().nodeWhereErrorOccured.toString();
  }
}
