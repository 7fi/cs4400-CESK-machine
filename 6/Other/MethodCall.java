import java.util.ArrayList;
import java.util.List;

public class MethodCall implements Expression  {
  Variable lhs;
  Variable methodName;
  List<Variable> variables;


  public MethodCall(Variable lhs, Variable methodName, List<Variable> variables){
    this.lhs = lhs;
    this.methodName = methodName;
    this.variables = new ArrayList<>(variables);
  }
  @Override
  public boolean isValid(Environment env) {
    return false;
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }
}

