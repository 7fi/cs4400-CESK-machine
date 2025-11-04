import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    ValidatorUtil.linkChildren(declarations, old2New, prefix);
    ValidatorUtil.linkChildren(statements, old2New, prefix);
    finalExpression.link(old2New, prefix);
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar) {

    for(iDeclaration dec : this.declarations){
      if (dec.typeCheck(SClasses, TVar).isEmpty()){
        return Optional.empty();
      }
    }
    for(iStatement stmt : this.statements){
      if (stmt.typeCheck(SClasses, TVar).isEmpty()){
        return Optional.empty();
      }
    }

    return this.finalExpression.typeCheck(SClasses,TVar); // have to return something to indicate true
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

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(method ");
    sb.append(this.methodName.toString());
    sb.append(" (");
    for (iVariable  param: this.parameters) sb.append(param.toString()).append(" ");
    sb.append(") ");
    for (iDeclaration dec: this.declarations) sb.append(dec.toString()).append(" ");
    for (iStatement stmt: this.statements) sb.append(stmt.toString()).append(" ");
    sb.append(this.finalExpression.toString());
    sb.append(")\n");
    return sb.toString();
  }
}
