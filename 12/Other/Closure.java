import java.util.ArrayList;
import java.util.List;

public class Closure {
//  Block ast;

  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;
  Environment environment;

  // Base Constructor: use for initializing the first closure in the kontinuation upon initilazing the CESKState
  public Closure(ProgramNode ast, Environment environment) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    this.finalExpression = ast.finalExpression;
    this.environment = environment;
  }

  // used search discovers a nested block
  public Closure(BlockNode ast, Environment environment) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    // final Expression is "$" in this case
    this.environment = environment;
  }

// search enco
  public Closure(BlockNode ast, Environment environment, iExpression finalExpression) {
    this.declarations = new ArrayList<>(ast.declarations);
    this.statements = new ArrayList<>(ast.statements);
    this.finalExpression = finalExpression;
    this.environment = environment;
  }
}
