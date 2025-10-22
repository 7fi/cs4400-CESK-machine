import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class CESKState {
  public ASTNode control = new Search();
  public Map<Location, Value> store = new HashMap<Location, Value>();
  public Stack<Closure> kontinuation = new Stack<Closure>();


  public CESKState() {}
  public CESKState(ProgramNode k) {
    this.kontinuation.push(new Closure(k, new Environment()));
  }

  // class object
  public Value evaluateVar(Variable var) {
    Location loc = this.getEnvironment().get((VariableNode) var);

    return store.get(loc);
  }

  public void storeVar(VariableNode var, Value val) {
    Location loc = this.getEnvironment().get(var);
    store.put(loc, val);
  }

  public boolean isFinal(){
    return control instanceof Value && this.kontinuation.isEmpty();
  }

  public Closure getCurrentClosure(){
    return kontinuation.peek();
  }

  public Environment getEnvironment(){
    return getCurrentClosure().environment;
  }

}
