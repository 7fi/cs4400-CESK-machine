import java.util.ArrayList;
import java.util.List;

public class MethodCall implements Expression, StepThrough  {
  Variable lhs;
  Variable methodName;
  List<Variable> variables;


  public MethodCall(Variable lhs, Variable methodName, List<Variable> variables){
    this.lhs = lhs;
    this.methodName = methodName;
    this.variables = new ArrayList<>(variables);
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    // Don't validate method name at this point because it is undecidable
    ValidatorUtil.validateChildren(variables, env, vr);
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }


  @Override
  public CESKState step(CESKState cesk) {
    if(!cesk.evaluateVar(this.lhs).isObject()){
      System.out.print("\"run-time error\" method call");
      System.exit(1);
    }

    ClassObject o = (ClassObject) cesk.evaluateVar(this.lhs);
    ClassNode c = (ClassNode) cesk.getEnvironment().classes.get(o.className);
    if(!c.containsMethod(methodName)){
      System.out.print("\"run-time error\" method call");
      System.exit(1);
    }

    MethodNode m = (MethodNode) c.getMethod(methodName);
    if(m.parameters.size() != variables.size()){
      System.out.print("\"run-time error\" method call");
      System.exit(1);
    }

    // after
    cesk.control = new Search();

    Environment methodEnv = new Environment();
    methodEnv.classes.putAll(cesk.getEnvironment().classes);

    // thisL = ...
    // s = [thisL = obj],...
    VariableNode thisvar = new VariableNode("this");
    methodEnv.put(thisvar);
    cesk.store.put(methodEnv.get(thisvar),o);

    //s[xl* = v*]
    for(int i = 0; i < variables.size(); i++){
      // Put parameter into method environment
      VariableNode parami =(VariableNode) m.parameters.get(i);
      Location newLoc = methodEnv.put(parami);

      // get value of variable being passed in
      VariableNode variableNodeI = (VariableNode) this.variables.get(i);
      Value newVal = cesk.evaluateVar(variableNodeI);

      // store corresponding parameters with the value passed in
      cesk.store.put(newLoc, newVal);
    }

    // push[cl, k]
    Closure closure = new Closure(new BlockNode(m.declarations, m.statements), methodEnv, m.finalExpression);
    cesk.kontinuation.push(closure);

    return cesk;
  }

  public void searchTransition(CESKState cesk){
    cesk.control = this;
  }

  @Override
  public Expression incrementName() {
    List<Variable> variables = new ArrayList<>();
    for (Variable var : this.variables){
      variables.add((Variable) var.incrementName());
    }
    return new MethodCall((Variable)this.lhs.incrementName(), this.methodName, variables);
  }
}

