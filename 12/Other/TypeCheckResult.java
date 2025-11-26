import java.util.Optional;

public final class TypeCheckResult extends ValidationResult {

  @Override
  public String getError() {
    if (errors.isEmpty()) {
      return "";
    }

    return "\"type error\"";
  }

  Optional<iType> insertErrorAndReturnEmpty(iASTNode nodeWhereErrorOccured, String message) {
    this.add(new ASTErrorNode(nodeWhereErrorOccured, message));
    return Optional.empty();
  }

}
