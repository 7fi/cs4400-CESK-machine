public class Closure {
  Block ast;
  Environment environment;

  public Closure(Block ast, Environment environment) {
    this.ast = ast;
    this.environment = environment;
  }


}
