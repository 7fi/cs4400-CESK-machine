import java.util.Map;
import java.util.Optional;

public class VariableNode implements iVariable, iStepThrough {
  String name;
  VariableNode(String n) { this.name = n; }
  public String toString() { return name; }

  @Override
  public boolean equals(Object o) {
    if (o instanceof VariableNode) {
      return this.name.equals(((VariableNode)o).name);
    }
    return false;
  }
  public int hashCode() {
    return this.name.hashCode();
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
//    if(!env.containsVariable(this)){
//      System.err.println(env.variables);
//      System.err.println(this.toString());
//    }
    if(!env.containsVariable(this)){
      vr.add(new ASTErrorNode(this,"\"undeclared variable error\""));
    }
  }

  @Override
  public iASTNode deepCopy() {
    return new VariableNode(this.name);
  }

  @Override
  public CESKState step(CESKState cesk) {
    cesk.control = cesk.evaluateVar(this);
    return cesk;
  }

  @Override
  public iExpression incrementName() {
    return new VariableNode("_" + this.name);
  }

  public void link(Map<iVariable,iVariable> old2New, iVariable prefix) {
    if(!((VariableNode) prefix).name.equals("")){
      String newName = ((VariableNode) prefix).name + "$" + this.name;
      this.name = newName;
    }
  }

  @Override
  public iVariable prefixName(iVariable prefix) {
    return new VariableNode(prefix + "$" + this.name);
  }

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr){
    if (!TVar.containsKey(this)){
      tcr.add(new ASTErrorNode(this,"tvar did not contain " + this.name + "variable "));
      return Optional.empty();
    }

    return Optional.of(TVar.get(this));
  }

}