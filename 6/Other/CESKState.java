import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class CESKState {
  public ASTNode control = new Search();

  // store (only 1 of)
  public Map<Location, GoodNumber> store = new HashMap<Location, GoodNumber>();
  // kontinuation
  public Stack<Closure> kontinuation = new Stack<Closure>();

  public CESKState() {}
  public CESKState(ProgramNode k) {
    this.kontinuation.push(new Closure(k, new Environment()));
  }

  public GoodNumber evaluateVar(VariableNode var) {
    Location loc = this.getEnvironment().get(var);

    return store.get(loc);
  }

  public void storeVar(VariableNode var, GoodNumber val) {
    Location loc = this.getEnvironment().get(var);
    store.put(loc, val);
  }

  public boolean isFinal(){
    return control instanceof GoodNumber && this.kontinuation.isEmpty();
  }

  public Closure getCurrentClosure(){
    return kontinuation.peek();
  }

  public Environment getEnvironment(){
    return getCurrentClosure().environment;
  }

}
