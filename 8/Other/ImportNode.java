public class ImportNode implements iImport {

  iVariable moduleName;

  public ImportNode(iVariable moduleName) {
    this.moduleName = moduleName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }
}
