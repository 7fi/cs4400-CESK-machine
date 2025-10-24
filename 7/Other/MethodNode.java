import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MethodNode implements iMethod{
  iVariable methodName;
  List<iVariable> parameters;
  // class
  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;

  public MethodNode(iVariable methodName,
                    List<iVariable> parameters,
                    List<iDeclaration> declarations,
                    List<iStatement> statements,
                    iExpression finalExpression){
    this.methodName = methodName;
    this.parameters = new ArrayList<>(parameters);
    this.declarations = new ArrayList<>(declarations);
    this.statements = new ArrayList<>(statements);
    this.finalExpression = finalExpression;
  }

  @Override
  public iASTNode deepCopy() {
    return new MethodNode((VariableNode) this.methodName.deepCopy(),
            new ArrayList<>(this.parameters),
            new ArrayList<>(declarations), new ArrayList<>(statements),
            (VariableNode)this.finalExpression.deepCopy());
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.notAllUnique(parameters, vr);
    Environment methodEnv = new Environment(env);
    this.addParametersToEnvironment(methodEnv, vr);
    methodEnv.put(new VariableNode("this"));
    ValidatorUtil.validateChildren(declarations, methodEnv, vr);
    ValidatorUtil.validateChildren(statements, methodEnv, vr);
    finalExpression.validate(methodEnv, vr);
  }

  private void addParametersToEnvironment(Environment env, ValidationResult vr) {
    for(iVariable var : parameters){
      env.put((VariableNode) var);
    }
  }

}
