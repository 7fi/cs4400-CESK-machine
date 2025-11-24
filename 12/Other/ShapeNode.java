import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ShapeNode implements iType, iShape {
  List<iFieldType> fieldTypes;
  List<iMethodType> methodTypes;

  public ShapeNode(List<iFieldType> fieldTypes, List<iMethodType> methodTypeList) {
    this.fieldTypes = new ArrayList<>(fieldTypes);
    this.methodTypes = new ArrayList<>(methodTypeList);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    Set<iVariable> fieldTypeNames = new HashSet<>();
    for (iFieldType fieldType : fieldTypes) {
      fieldTypeNames.add(((FieldTypeNode)fieldType).fieldName);
    }
    Set<iVariable> methodTypeNames = new HashSet<>();
    for (iMethodType methodType : methodTypes) {
      methodTypeNames.add(((MethodTypeNode)methodType).methodName);
    }

    if (methodTypes.size() != methodTypeNames.size()) {
      vr.add(new ASTErrorNode(this, "\"duplicate method, field, or parameter name\""));
    }

    if (fieldTypes.size() != fieldTypeNames.size()) {
      vr.add(new ASTErrorNode(this, "\"duplicate method, field, or parameter name\""));
    }
  }

  @Override
  public iASTNode deepCopy() {
    return new ShapeNode(new ArrayList<>(this.fieldTypes), new ArrayList<>(this.methodTypes));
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
