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
    this.variables = new HashMap<Variable, Location>();
  }

  public Environment(Environment parent) {
    this();
    this.classes.putAll(parent.classes);
    this.variables.putAll(parent.variables);
  }

//  public Environment(Environment parent, List<Variable> vars) {
//    // x loc 1 val 2
//    // def x 3.0
//    this.classNames = parent.classNames;
//    variables.putAll(parent.variables);
//    // ALWAYS A NEW VARAIBLE ALWAYS OVERWRITE LOCATION
//    for(Variable var: vars){
//      variables.put(var, new Location());
//    }
//
//  }
//  public Environment(Environment parent, Variable className) {
//    this.classNames.add(className);
//    variables.putAll(parent.variables);
//  }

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
