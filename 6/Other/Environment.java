import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class Environment {
 // HashSet<Variable> variables = new HashSet<>();
  public Map<Variable, Location> variables = new HashMap<Variable, Location>();

  public Environment() {}

  public Environment(Environment parent, List<Variable> vars) {
    // x loc 1 val 2
    // def x 3.0
    variables.putAll(parent.variables);
    // ALWAYS A NEW VARAIBLE ALWAYS OVERWRITE LOCATION
    for(Variable var: vars){
      variables.put(var, new Location());
    }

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
}
