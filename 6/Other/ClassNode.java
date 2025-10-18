import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClassNode implements Class {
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
    // is class name alr in enviroment?
    // are there methods with the same name?
    // are there fields with the same name?
    // within a method no paramters are the same --> dispatch
//    if (env.classNames.contains(this.className)) {
//      vr.add("\"duplicate class nam2\"");
    // ERROR LOGIC THROWN IN PROGRAM NOW
//    }

    Environment classEnv = new Environment();
    classEnv.classNames.addAll(env.classNames);


    if (!allUnique(fields)) {
      vr.add("\"duplicate method, field, or parameter name\"");
    }

    if (!allUnique(methodNames())) {
      vr.add("\"duplicate method, field, or parameter name\"");
    }

    classEnv.put(new VariableNode("this"));

    for (iMethod m : methods) {
      m.validate(classEnv, vr);
    }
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

  @Override
  public ASTNode deepCopy() {
    return new ClassNode(this.className, this.fields, this.methods);
  }


  @Override
  public boolean equals(Object o) {
    if (o instanceof ClassNode) {
      if (this.className == ((ClassNode) o).className) {
        return true;
      } else {
        return false;
      }
    } else {
      return false;
    }
  }

  @Override
  public int hashCode() {
    return Objects.hash(className);
  }
}
