import java.util.ArrayList;
import java.util.List;

public class ClassConstructor implements Expression {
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
    if(!env.classNames.contains(this.className)){
      vr.add("\"undeclared variable error\"");
    }

    for(Variable variable: variables){
      variable.validate(env, vr);
    }
  }
}
