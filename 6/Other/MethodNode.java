import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MethodNode implements iMethod{
  Variable methodName;
  List<Variable> parameters;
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
    if(new HashSet<>(parameters).size() != parameters.size()) {
      vr.add("\"duplicate method, field, or parameter name\"");
    }
    for(Declaration dec : declarations){
      dec.validate(env, vr);
    }
    for(Statement statement : statements){
      statement.validate(env, vr);
    }
    finalExpression.validate(env, vr);
  }

}
