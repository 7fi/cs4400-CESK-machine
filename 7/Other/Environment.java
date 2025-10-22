import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class Environment {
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
  public boolean containsClass(Variable className) {
    return classes.containsKey(className);
  }

  public Location get(Variable var) {
    return variables.get(var);
  }

  public Location put(VariableNode var) {
    Location loc = new Location();
    variables.put(var, loc);
    return loc;
  }


  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("Environment:\n Classes:\n");
    for(Map.Entry<Variable, Class> entry : classes.entrySet()) {
      sb.append(entry.getKey().toString() + ": " + entry.getValue().toString() + "\n");
    }
    sb.append("Variables: \n");
    for(Map.Entry<Variable, Location> entry : variables.entrySet()) {
      sb.append(entry.getKey().toString() + ": " + entry.getValue().toString() + "\n");
    }
    return sb.toString();
  }
}
