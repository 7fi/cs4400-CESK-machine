import java.util.ArrayList;
import java.util.List;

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

    // get methods from class via class name
//    cesk.
    cesk.control = new ClassNode(this.className, this.variables, List.of());
    // TODO Check that number of fields matches number of parameters
    return null;
  }
}
