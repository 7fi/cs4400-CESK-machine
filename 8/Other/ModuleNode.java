import java.util.*;

public class ModuleNode implements iModule{

  iVariable moduleName;
  List<iImport> imports;
  iClass classNode;

  public ModuleNode(iVariable moduleName, List<iImport> imports, iClass classNode){
    this.moduleName = moduleName;
    this.imports = imports;
    this.classNode = classNode;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(env.modules.containsKey(moduleName)){
      vr.add(new ASTErrorNode(this, "\"duplicate module name\""));
    } else {
      ValidatorUtil.validateChildren(imports, env, vr);
      //TODO Can we check this here?
//      classNode.validate(env, vr);
      env.modules.put(moduleName, this);
    }
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    //TODO: Only link class names that have been imported
    // currently links all class names regardless of if they were imported
    classNode.link(old2New, this.moduleName);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(module ");
    sb.append(moduleName).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    sb.append(classNode.toString());
    sb.append(")\n");
    return sb.toString();
  }
}
