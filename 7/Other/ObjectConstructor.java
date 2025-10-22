import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ObjectConstructor implements Expression, StepThrough {
  Variable className;
  List<Variable> variables;

  public ObjectConstructor(Variable className, List<Variable> variables) {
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
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("ObjectConstructor: " + this.className.toString());
    for (Variable var : this.variables) sb.append(", ").append(var.toString());
    return sb.toString();
  }

  @Override
  public CESKState step(CESKState cesk) {
    Environment env = cesk.getEnvironment();

    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != ((ClassNode) env.classes.get(this.className)).fields.size()) {
      System.out.print("\"run-time error\" obj construction");
      System.exit(1);
    }

    Map<Variable, Location> fields = new HashMap<>();
    List<Variable> fieldNames =  ((ClassNode) env.classes.get(this.className)).fields;
    for (int i = 0; i < fieldNames.size(); i++) {
      Value val = cesk.evaluateVar(this.variables.get(i));
      Location l = new Location();
      cesk.store.put(l, val);
      fields.put(fieldNames.get(i), l);
    }

    cesk.control = new ClassObject(this.className, fields);
    return cesk;
  }

  @Override
  public Expression incrementName() {
    List<Variable> variables = new ArrayList<>();
    for (Variable var : this.variables){
      variables.add((Variable) var.incrementName());
    }
    return new ObjectConstructor(this.className, variables);
  }
}
