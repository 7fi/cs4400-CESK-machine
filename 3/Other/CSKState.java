import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CSKState {
  public ASTNode control = new Search();
  public Map<VariableNode, GoodNumber> store = new HashMap<VariableNode, GoodNumber>();
  public List<Statement> statements;
  public Expression finalExpression;

  public CSKState() {}
  public CSKState(ProgramNode k) {
    if (k != null) {
      this.statements = k.statements;
      this.finalExpression = k.finalExpression;
    } else {
      this.runtimeError();
    }
  }

  public GoodNumber evaluateVar(VariableNode var) {
    if (store.containsKey(var)) {
      return store.get(var);
    } else {
      this.runtimeError();
    }
    return null;
  }

  public void storeVar(VariableNode var, GoodNumber val) {
    store.put((VariableNode) var, val);
  }

  public boolean isFinal(){
    return control instanceof GoodNumber && statements.isEmpty();
  }


  public void runtimeError(){
    System.out.print("\"run-time error\"");
    System.exit(1);
  }
}
