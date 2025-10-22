import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MethodNode implements iMethod{
  Variable methodName;
  List<Variable> parameters;
  // class
  List<Declaration> declarations;
  List<Statement> statements;
  Expression finalExpression;

  public MethodNode(Variable methodName,
                    List<Variable> parameters,
                    List<Declaration> declarations,
                    List<Statement> statements,
                    Expression finalExpression){
    this.methodName = methodName;
    this.parameters = new ArrayList<>(parameters);
    this.declarations = new ArrayList<>(declarations);
    this.statements = new ArrayList<>(statements);
    this.finalExpression = finalExpression;
  }

  @Override
  public ASTNode deepCopy() {
    return null;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.notAllUnique(parameters, vr);
    Environment methodEnv = new Environment(env);
    this.addParametersToEnvironment(methodEnv, vr);
    ValidatorUtil.validateChildren(declarations, methodEnv, vr);
    ValidatorUtil.validateChildren(statements, methodEnv, vr);
    finalExpression.validate(methodEnv, vr);
  }

  private void addParametersToEnvironment(Environment env, ValidationResult vr) {
    for(Variable var : parameters){
      env.variables.put(var, new Location());
    }
  }

}
