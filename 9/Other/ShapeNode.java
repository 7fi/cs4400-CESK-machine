import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShapeNode implements iShape {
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
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("((");
    for (iFieldType ft : fieldTypes) sb.append(ft.toString()).append(" ");
    sb.append(") (");
    for (iMethodType mt : methodTypes) sb.append(mt.toString()).append(" ");
    sb.append("))");
    return sb.toString();
  }
}
