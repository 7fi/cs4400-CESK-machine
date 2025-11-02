import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class CESKState {
  public iASTNode control = new Search();
  public Environment environment = new Environment(); // not currently used
  public Map<Location, iValue> store = new HashMap<>();
  public Stack<Closure> kontinuation = new Stack<>();

  public CESKState() {}
  public CESKState(ProgramNode k) {
    Environment env = new Environment();
    for (iClass c : k.classes){
      env.classes.put(((ClassNode)c).className, c);
    }
    this.kontinuation.push(new Closure(k, env));
  }

  // class object
  public iValue evaluateVar(iVariable var) {
    Location loc = this.getEnvironment().get((VariableNode) var);
    return store.get(loc);
  }

  public void storeVar(VariableNode var, iValue val) {
    Location loc = this.getEnvironment().get(var);
    store.put(loc, val);
  }

  public boolean isFinal(){
//    System.err.println("Checking if final:" + (control instanceof ErrorNode));
//    System.err.println(this.getCurrentClosure().declarations.isEmpty());
//    System.err.println(this.getCurrentClosure().statements.isEmpty());
//    System.err.println(this.kontinuation.size() == 1);

    return (control instanceof iValue
            && this.getCurrentClosure().declarations.isEmpty()
            && this.getCurrentClosure().statements.isEmpty()
            && this.kontinuation.size() == 1) || control instanceof ASTErrorNode;
  }

  public Closure getCurrentClosure(){
    return kontinuation.peek();
  }

  public Environment getEnvironment(){
    return getCurrentClosure().environment;
  }

  public boolean closureStatementsAreMt() {
    return this.getCurrentClosure().statements.isEmpty();
  }

  public boolean kontinutationIsAtBase() {
    return this.kontinuation.size() == 1;
  }
  public boolean closeureDeclerationsAreMt() {
    return  this.getCurrentClosure().declarations.isEmpty();
  }


}
