import java.util.List;

public class Closure {
//  Block ast;

  List<Declaration> declarations;
  List<Statement> statements;
  Expression finalExpression;
  Environment environment;

  public Closure(ProgramNode ast, Environment environment) {
    this.declarations = ast.declarations;
    this.statements = ast.statements;
    this.finalExpression = ast.finalExpression;
    this.environment = environment;
  }

  public Closure(BlockNode ast, Environment environment) {
    this.declarations = ast.declarations;
    this.statements =  ast.statements;
    // final Expression is "$" in this case
    this.environment = environment;
  }


}
