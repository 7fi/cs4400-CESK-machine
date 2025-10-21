import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class CESKState {
  public ASTNode control = new Search();
//   public Environment environment = new Environment();

  // store (only 1 of)
// mapping <locations, expression>
  public Map<Location, Value> store = new HashMap<Location, Value>();
  // kontinuation
  public Stack<Closure> kontinuation = new Stack<Closure>();
//  public List<Statement> statements;
//  public Expression finalExpression;
  // environment:
// mapping< varaible, location>public Map<Variable, Location> environment = new HashMap<>();


  public CESKState() {}
  public CESKState(ProgramNode k) {
    this.kontinuation.push(new Closure(k, new Environment()));
  }

  // variable node
  // varaiblenode.value(

  // class object
  public Value evaluateVar(Variable var) {
    Location loc = this.getEnvironment().get((VariableNode) var);

//    System.err.println("Getting variable: " + ((VariableNode)var).name + " at location: " + loc + " With value" + store.get(loc).toString());
//    System.err.println("Printing Store:");
//    for (Map.Entry<Location, Value> pair : store.entrySet()) {
//    System.err.println(pair.getKey().toString() + ", " + pair.getValue().toString());
//    }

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
//    System.err.println(kontinuation.size());
    return kontinuation.peek();
  }

  public Environment getEnvironment(){
    return getCurrentClosure().environment;
  }

}
