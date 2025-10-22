import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class Environment {
 // HashSet<Variable> variables = new HashSet<>();
  public Map<Variable, Class> classes;
  public Map<Variable, Location> variables;

  public Environment() {
    this.classes = new HashMap<>();
    this.variables = new HashMap<>();
  }

  public Environment(Environment parent) {
    this();
    this.classes.putAll(parent.classes);
    this.variables.putAll(parent.variables);
  }

  public boolean containsVariable(Variable v) {
    return variables.containsKey(v);
  }

  public Location get(VariableNode var) {
    return variables.get(var);
  }

  public Location put(VariableNode var) {
    Location loc = new Location();
    variables.put(var, loc);
    return loc;
  }
  public boolean containsClass(Variable className) {
    return classes.containsKey(className);
  }
}
