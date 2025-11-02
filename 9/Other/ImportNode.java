import java.util.Map;

public class ImportNode implements iImport {

  iVariable moduleName;

  public ImportNode(iVariable moduleName) {
    this.moduleName = moduleName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(!env.modules.containsKey(moduleName)) {
      vr.add(new ASTErrorNode(this, "\"undeclared variable error\""));
    }
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public String toString() {
    return "(import " + moduleName + ")\n";
  }
}
