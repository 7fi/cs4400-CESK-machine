import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ClassNode implements iClass{
  public iVariable className;
  List<iVariable> fields;
  List<iMethod> methods;
  iShape shape;

  public ClassNode(iVariable name, List<iVariable> fields, List<iMethod> methods){
    this.className = name;
    this.fields = new ArrayList<>(fields);
    this.methods = new ArrayList<>(methods);
    this.shape = null;
  }

  public ClassNode(iVariable name, List<iVariable> fields, List<iMethod> methods, iShape shape){
    this.className = name;
    this.fields = new ArrayList<>(fields);
    this.methods = new ArrayList<>(methods);
    this.shape = shape;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    Environment classEnv = new Environment();
    classEnv.classes.putAll(env.classes);
    ValidatorUtil.notAllUnique(fields, vr);
    ValidatorUtil.notAllUnique(methodNames(), vr);

    // this --> ? should be valid within methods
    classEnv.put(new VariableNode("this"));
    ValidatorUtil.validateChildren(this.methods,classEnv, vr);
  }

  private List<iVariable> methodNames() {
    List<iVariable> names = new ArrayList<>();
    for (iMethod m : methods) {
      names.add(((MethodNode)m).methodName);
    }
    return names;
  }

  private static boolean allUnique(List<iVariable> given) {
    return new HashSet<>(given).size() == given.size();
  }

  public boolean containsMethod(iVariable methodName) {
    return this.getMethod(methodName) != null;
  }

  public iMethod getMethod(iVariable methodName) {
    for (iMethod m : methods) {
      if(((MethodNode)m).methodName.equals(methodName)){
        return m;
      }
    }
    return null;
  }

  public boolean typeCheck(){
    return false;
  }

  @Override
  public iASTNode deepCopy() {
    return new ClassNode(this.className, this.fields, this.methods);
  }

  @Override
  public void link(Map<iVariable, iVariable> renamed, iVariable prefix) {
    VariableNode oldName = (VariableNode) this.className.deepCopy();
    this.className.link(renamed, prefix);
    renamed.put(oldName, this.className);

    for(iMethod m : methods){
      m.link(renamed, new VariableNode(""));
    }
  }


  @Override
  public boolean equals(Object o) {
    if (o instanceof ClassNode) {
      return (this.className == ((ClassNode) o).className);
    } else {
      return false;
    }
  }

  @Override
  public int hashCode() {
    return Objects.hash(className);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(class ");
    sb.append(this.className.toString());
    sb.append("(");
    for (iVariable p: this.fields) sb.append(p.toString()).append(" ");
    sb.append(")");
    for (iMethod var : this.methods) sb.append(var.toString()).append(" ");
    sb.append(")\n");
    return sb.toString();
  }
}
