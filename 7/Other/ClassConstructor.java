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
    Environment env = cesk.getEnvironment();

    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != ((ClassNode) env.classes.get(this.className)).fields.size()) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }

    cesk.control = new ClassNode(this.className, this.variables, List.of());
    return null;
  }
}
