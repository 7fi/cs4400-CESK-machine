import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClassNode implements Class{
  Variable className;
  List<Variable> fields;
  List<iMethod> methods;

  public ClassNode(Variable name, List<Variable> fields, List<iMethod> methods){
    this.className = name;
    this.fields = new ArrayList<>(fields);
    this.methods = new ArrayList<>(methods);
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

  private List<Variable> methodNames() {
    List<Variable> names = new ArrayList<>();
    for (iMethod m : methods) {
      names.add(((MethodNode)m).methodName);
    }
    return names;
  }

  private static boolean allUnique(List<Variable> given) {
    return new HashSet<>(given).size() == given.size();
  }

  public boolean containsMethod(Variable methodName) {
    return this.getMethod(methodName) != null;
  }

  public iMethod getMethod(Variable methodName) {
    for (iMethod m : methods) {
      if(((MethodNode)m).methodName.equals(methodName)){
        return m;
      }
    }
    return null;
  }

  @Override
  public ASTNode deepCopy() {
    return new ClassNode(this.className, this.fields, this.methods);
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
    sb.append("Classname: " + className);
    for (Variable f : fields) {
      sb.append("Field: " + f);
    }
    return sb.toString();
  }
}
