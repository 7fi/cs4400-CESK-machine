import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ValidatorUtil {
  public static <T extends iASTNode> void validateChildren(List<T> children, Environment env, ValidationResult vr) {
    if (!children.isEmpty() && children.get(0) instanceof iDeclaration) {
      for (iASTNode node : children) {
        iDeclaration dec = (iDeclaration) node;
        dec.validate(env, vr);
        env.variables.put(((DeclarationNode) dec).variable, new Location());
      }
    } else {
      for(T node: children){
        node.validate(env, vr);
      }
    }

  }

  public static <T extends iASTNode> void linkChildren(List<T> children, Map<iVariable, iVariable> old2New, iVariable prefix) {
      for(T node: children){
        node.link(old2New, prefix);
      }
  }

  public static boolean notAllUnique(List<iVariable> given) {
    return new HashSet<>(given).size() != given.size();
  }

  public static void notAllUnique(List<iVariable> given, ValidationResult vr) {
    if(new HashSet<>(given).size() != given.size()) {
      vr.add(new ASTErrorNode(new VariableNode(""),"\"duplicate method, field, or parameter name\""));
    }
  }

  public static void hasUndeclaredVariableError(iVariable className,
                                               Environment env,
                                               ValidationResult vr) {
    if (!env.containsClass(className)) {
      vr.add(new ASTErrorNode(new VariableNode(""), "\"undeclared variable error\""));
    }
  }
}
