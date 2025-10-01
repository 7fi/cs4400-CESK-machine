import java.util.HashSet;
import java.util.List;

public class Environment {
  HashSet<Variable> variables = new HashSet<>();

  public Environment() {}

  public Environment(Environment parent, List<Declaration> declarations) {
    for(Declaration dec: declarations){
      variables.add(((DeclarationNode) dec).variable);
    }
    this.variables.addAll(parent.variables);
  }
  public boolean containsVariable(Variable v) {
    return variables.contains(v);
  }

}
