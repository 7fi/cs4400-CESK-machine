import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassConstructor implements Expression, StepThrough {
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
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
    ValidatorUtil.validateChildren(this.variables, env, vr);
  }

  @Override
  public CESKState step(CESKState cesk) {
    Environment env = cesk.getEnvironment();

    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != ((ClassNode) env.classes.get(this.className)).fields.size()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }

    Map<Variable, Location> fields = new HashMap<>();
    for(Variable variable: this.variables){
      Value val = cesk.evaluateVar(variable);
      Location l = new Location();
      cesk.store.put(l, val);
      fields.put(variable, l);
    }

    cesk.control = new ClassObject(this.className, fields);
    return cesk;
  }
}
