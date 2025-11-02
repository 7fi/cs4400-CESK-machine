import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ObjectConstructor implements iExpression, iStepThrough {
  iVariable className;
  List<iVariable> variables;

  public ObjectConstructor(iVariable className, List<iVariable> variables) {
    this.className = className;
    this.variables = new ArrayList<>(variables);
  }

  @Override
  public iASTNode deepCopy() {
    return new ObjectConstructor(this.className, new ArrayList<>(this.variables));
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    if(old2New.containsKey(this.className)) {
      this.className = old2New.get(this.className);
    }
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
    ValidatorUtil.validateChildren(this.variables, env, vr);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(new ");
    sb.append(this.className.toString());
    sb.append("(");
    for (iVariable var : this.variables) sb.append(var.toString()).append(" ");
    sb.append("))");
    return sb.toString();
  }


  @Override
  public CESKState step(CESKState cesk) {
    Environment env = cesk.getEnvironment();

    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != ((ClassNode) env.classes.get(this.className)).fields.size()) {
      cesk.control = new ASTErrorNode(this, "mismatch in param amount in object constructor");
      return cesk;
    }

    Map<iVariable, Location> fields = new HashMap<>();
    List<iVariable> fieldNames =  ((ClassNode) env.classes.get(this.className)).fields;
    for (int i = 0; i < fieldNames.size(); i++) {
      iValue val = cesk.evaluateVar(this.variables.get(i));
      Location l = new Location();
      cesk.store.put(l, val);
      fields.put(fieldNames.get(i), l);
    }

    cesk.control = new ClassObject(this.className, fields);
    return cesk;
  }

  @Override
  public iExpression incrementName() {
    List<iVariable> variables = new ArrayList<>();
    for (iVariable var : this.variables){
      variables.add((iVariable) var.incrementName());
    }
    return new ObjectConstructor(this.className, variables);
  }
}
