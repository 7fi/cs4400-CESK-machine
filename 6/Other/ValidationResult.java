import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ValidationResult {
  private final List<String> errors = new ArrayList<>();
  public void add(String msg) { errors.add(msg); }
  public boolean ok() { return errors.isEmpty(); }
  public List<String> messages() { return errors; }
  public Optional<String> first() {
    return errors.isEmpty() ? Optional.empty() : Optional.of(errors.getFirst());
  }
}
