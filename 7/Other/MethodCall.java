import java.util.ArrayList;
import java.util.List;

public class MethodCall implements Expression, StepThrough  {
  Variable lhs;
  Variable methodName;
  List<Variable> variables;


  public MethodCall(Variable lhs, Variable methodName, List<Variable> variables){
    this.lhs = lhs;
    this.methodName = methodName;
    this.variables = new ArrayList<>(variables);
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    // Don't validate method name at this point because it is undecidable
    for(Variable variable: variables){
      variable.validate(env, vr);
    }
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public CESKState step(CESKState cesk) {
    return null;
  }
}

