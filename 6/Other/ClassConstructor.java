import java.util.ArrayList;
import java.util.List;

public class ClassConstructor implements Expression {
  Variable className;
  List<Variable> variables;

  public ClassConstructor(Variable className, List<Variable> variables) {
    this.className = className;
    this.variables = new ArrayList<>(variables);
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public boolean isValid(Environment env) {
    return false;
  }
}
