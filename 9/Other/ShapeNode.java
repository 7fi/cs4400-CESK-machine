import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShapeNode implements iType, iShape {
  List<iFieldType> fieldTypes;
  List<iMethodType> methodTypes;

  public ShapeNode(List<iFieldType> fieldTypes, List<iMethodType> methodTypeList){
    this.fieldTypes = new ArrayList<>(fieldTypes);
    this.methodTypes = new ArrayList<>(methodTypeList);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public iASTNode deepCopy() {
    return new ShapeNode(this.fieldTypes, this.methodTypes);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("((");
    for (iFieldType ft : fieldTypes) sb.append(ft.toString()).append(" ");
    sb.append(") (");
    for (iMethodType mt : methodTypes) sb.append(mt.toString()).append(" ");
    sb.append("))");
    return sb.toString();
  }

  public iType getFieldType(iVariable fieldName) {
    for (iFieldType ft : fieldTypes) {
      if (((FieldTypeNode)ft).fieldName.equals(fieldName)) {
        return ((FieldTypeNode)ft).fieldType;
      }
    }
    return null; // or Optional.empty() if you prefer
  }

  public iMethodType getMethodName(iVariable methodName) {
    for (iMethodType ft : methodTypes) {
      if (((MethodTypeNode)ft).methodName.equals(methodName)) {
        return ft;
      }
    }
    return null; // or Optional.empty() if you prefer
  }

  @Override
  public boolean equals(Object obj) {
    if(obj instanceof ShapeNode other){
      System.err.println(this);
      System.err.println(other);
      if(other.fieldTypes.size() != fieldTypes.size()){
        return false;
      }
      if(other.methodTypes.size() != methodTypes.size()){
        return false;
      }

      for (int i = 0; i < fieldTypes.size(); i++) {
        if(!this.fieldTypes.get(i).equals(other.fieldTypes.get(i))){
          return false;
        }
      }
      for (int i = 0; i < methodTypes.size(); i++) {
        if(!this.methodTypes.get(i).equals(other.methodTypes.get(i))){
          return false;
        }
      }
      return true;
    }
    return false;
  }
}
