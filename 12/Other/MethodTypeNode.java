import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MethodTypeNode implements iMethodType {
  iVariable methodName;
  List<iType> parameters;
  iType returnType;

  public MethodTypeNode(iVariable methodName, List<iType> parameters ,iType returnType) {
    this.methodName = methodName;
    this.parameters = parameters;
    this.returnType = returnType;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }


  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }
  @Override
  public boolean equals(Object obj) {
    if(obj instanceof MethodTypeNode other){
      if(!methodName.equals(other.methodName) || !returnType.equals(other.returnType)){
        return false;
      }
      if(parameters.size() != other.parameters.size()) {
        return false;
      }
      for (int i = 0; i < parameters.size(); i++) {
        if(!parameters.get(i).equals(other.parameters.get(i))){
          return false;
        }
      }
      return true;
    }else {
      return false;
    }
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    sb.append(methodName.toString()).append(" ");
    sb.append("(");
    for(iType type: parameters){
      sb.append(type.toString()).append(" ");
    }
    sb.append(")");
    sb.append(returnType.toString());
    sb.append(")");
    return sb.toString();
  }
}
