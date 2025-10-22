import java.util.ArrayList;
import java.util.List;

public class ClassConstructor implements Expression {
  Variable className;
  List<Variable> variables;

  // (new ClassName (Variable^*))
  public ClassConstructor(Variable className, List<Variable> variables) {
    this.className = className;
    this.variables = new ArrayList<>(variables);
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
    ValidatorUtil.validateChildren(this.variables, env, vr);
  }
}
