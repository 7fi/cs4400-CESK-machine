import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassConstructor implements Expression, StepThrough {
  Variable className;
  List<Variable> variables;

  public ClassConstructor(Variable className, List<Variable> variables) {
    this.className = className;
    this.variables = new ArrayList<>(variables);
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  //  (new ClassName (Variable^*))
  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(!env.containsClass(this.className)) {
      vr.add("\"undeclared variable error\"");
    }

    for(Variable variable: variables){
      variable.validate(env, vr);
    }
  }

  @Override
  public CESKState step(CESKState cesk) {
    Environment env = cesk.getEnvironment();

    System.err.println(env.classes);
    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != ((ClassNode) env.classes.get(this.className)).fields.size()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }
//    new C (x)
//c-> x
// class c (x)
// (def x 10.0)
// (def y = (new C (x)))
// (y --> x)

    Map<Variable, Location> fields = new HashMap<>();
    for(Variable variable: this.variables){
      Value val = cesk.evaluateVar(variable);
      Location l = new Location();
      cesk.store.put(l, val);
      fields.put(variable, l);
    }

    cesk.control = new ClassObject(this.className, fields);
    return cesk;
  }
}
