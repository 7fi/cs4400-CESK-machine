import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class CESKState {
  public ASTNode control = new Search();
  public Environment environment = new Environment();

  // store (only 1 of)
// mapping <locations, expression>
  public Map<Location, GoodNumber> store = new HashMap<Location, GoodNumber>();
  // kontinuation
  public Stack<Closure> kontinuation = new Stack<Closure>();
//  public List<Statement> statements;
//  public Expression finalExpression;
  // environment:
// mapping< varaible, location>public Map<Variable, Location> environment = new HashMap<>();


  public CESKState() {}
  public CESKState(ProgramNode k) {
    if (k != null) {
      // needs to make a stack of closures
      this.kontinuation.push(new Closure(k, environment));
    } else {
      this.runtimeError();
    }
  }

  //TODO potentially need to revert back to runtime error maybe not
  public GoodNumber evaluateVar(VariableNode var) {
    return store.get(environment.get(var));

  }

  public void storeVar(VariableNode var, GoodNumber val) {
    store.put(environment.get(var), val);
  }

  public boolean isFinal(){
    return control instanceof GoodNumber && kontinuation.isEmpty();
  }


  public void runtimeError(){
    System.out.print("\"run-time error\"");
    System.exit(1);
  }
}
