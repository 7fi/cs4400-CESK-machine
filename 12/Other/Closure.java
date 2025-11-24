import java.util.ArrayList;
import java.util.List;

public class Closure {
//  Block ast;

  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;
  Environment environment;

  public Closure(ProgramNode ast, Environment environment) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    this.finalExpression = ast.finalExpression;
    this.environment = environment;
  }

  public Closure(BlockNode ast, Environment environment) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    // final Expression is "$" in this case
    this.environment = environment;
  }

  public Closure(BlockNode ast, Environment environment, iExpression finalExpression) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    this.finalExpression = finalExpression;
    this.environment = environment;
  }
}
