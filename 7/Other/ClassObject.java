import java.util.List;
import java.util.Map;

public class ClassObject implements Value {
  public Variable className;
  public Map<Variable, Location> fields;

  public ClassObject(Variable className, Map<Variable, Location> fields) {
    this.className = className;
    this.fields = fields;
  }

  @Override
  public boolean isGoodNumber() {
    return false;
  }

  @Override
  public boolean isObject() {
    return true;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    // not possible to validate a classobject, we know its well formed
  }

  @Override
  public ASTNode deepCopy() {
    return new ClassObject(this.className, this.fields);
  }
}
