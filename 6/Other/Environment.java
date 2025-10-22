import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class Environment {
 // HashSet<Variable> variables = new HashSet<>();
  public HashSet<Variable> classNames;
  public Map<Variable, Location> variables;

  public Environment() {
    this.classNames = new HashSet<>();
    this.variables = new HashMap<>();
  }

  public Environment(Environment parent) {
    this();
    this.classNames.addAll(parent.classNames);
    this.variables.putAll(parent.variables);
  }

  public boolean containsVariable(Variable v) {
    return variables.containsKey(v);
  }
  public boolean containsClass(Variable c) {
    return classNames.contains(c);
  }

  public Location get(VariableNode var) {
    return variables.get(var);
  }

  public Location put(VariableNode var) {
    Location loc = new Location();
    variables.put(var, loc);
    return loc;
  }
}
