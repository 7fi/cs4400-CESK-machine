import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class Environment {
  public Map<iVariable, iClass> classes;
  public Map<iVariable, iModule> modules;
  public Map<iVariable, Location> variables;

  public Environment() {
    this.modules = new HashMap<>();
    this.classes = new HashMap<>();
    this.variables = new HashMap<>();
  }

  public Environment(Environment parent) {
    this();
    this.classes.putAll(parent.classes);
    this.modules.putAll(parent.modules);
    this.variables.putAll(parent.variables);
  }

  public boolean containsVariable(iVariable v) {
    return variables.containsKey(v);
  }
  public boolean containsClass(iVariable className) {
    return classes.containsKey(className);
  }

  public Location get(iVariable var) {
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
    for(Map.Entry<iVariable, iClass> entry : classes.entrySet()) {
      sb.append(entry.getKey().toString() + ": " + entry.getValue().toString() + "\n");
    }
    sb.append("Variables: \n");
    for(Map.Entry<iVariable, Location> entry : variables.entrySet()) {
      sb.append(entry.getKey().toString() + ": " + entry.getValue().toString() + "\n");
    }
    return sb.toString();
  }
}
