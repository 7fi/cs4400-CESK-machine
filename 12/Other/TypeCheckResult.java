public final class TypeCheckResult extends ValidationResult {

  @Override
  public String getError() {
    if (errors.isEmpty()) {
      return "";
    }

    return "\"type error\"";
  }
}
