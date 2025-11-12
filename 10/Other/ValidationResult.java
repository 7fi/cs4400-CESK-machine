import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ValidationResult {
  private static final Map<String, Integer> PRIORITY = Map.of(
          "\"duplicate module name\"", 1,
          "\"duplicate method, field, or parameter name\"", 2,
          "\"bad import\"", 3,
          "\"undeclared variable error\"", 4
  );
  public final List<ASTErrorNode> errors = new ArrayList<>();
  public void add(ASTErrorNode errorNode) {
    errors.add(errorNode);
  }
  public boolean ok() {
    return errors.isEmpty();
  }
  public void printAllErrors() {
    for (ASTErrorNode errorNode : errors) {
      System.err.println(errorNode.toString() + errorNode.nodeWhereErrorOccured);
    }
  }
  public String getError() {
    if (errors.isEmpty()) {
      return "";
    }

    ASTErrorNode best = getHighestPriorityError();
    return best == null ? "" : best.message;
  }

  private ASTErrorNode getHighestPriorityError() {
    if (errors.isEmpty()) {
      return null;
    }

    return Collections.min(
            errors,
            (e1, e2) -> {
              int p1 = PRIORITY.getOrDefault(e1.message, Integer.MAX_VALUE);
              int p2 = PRIORITY.getOrDefault(e2.message, Integer.MAX_VALUE);
              return Integer.compare(p1, p2);
            }
    );
  }
}
