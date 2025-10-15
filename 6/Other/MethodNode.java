import java.util.ArrayList;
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
  public boolean isValid(Environment env) {
    return false;
  }
}
