import java.util.HashSet;
import java.util.List;

public class ValidatorUtil {
  public static <T extends ASTNode> void validateChildren(List<T> children, Environment env, ValidationResult vr) {
    for(T node: children){
      node.validate(env, vr);
    }
  }
  public static void validateDeclarations(List<Declaration> declarations, Environment env, ValidationResult vr) {
    for (Declaration dec : declarations) {
      dec.validate(env, vr);
      env.variables.put(((DeclarationNode) dec).variable, new Location());
    }
  }

  public static boolean notAllUnique(List<Variable> given) {
    return new HashSet<>(given).size() != given.size();
  }

  public static void notAllUnique(List<Variable> given, ValidationResult vr) {
    if(new HashSet<>(given).size() != given.size()) {
      vr.add("\"duplicate method, field, or parameter name\"");
    }
  }

  public static void hasUndeclaredVariableError(Variable className,
                                               Environment env,
                                               ValidationResult vr) {
    if (!env.classNames.contains(className)) {
      vr.add("\"undeclared variable error\"");
    }
  }
}
