import java.util.Map;
import java.util.Optional;

public class FieldTypeNode implements iFieldType {
  iVariable fieldName;
  iType fieldType;

  public FieldTypeNode(iVariable fieldName, iType fieldType) {
    this.fieldName = fieldName;
    this.fieldType = fieldType;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public boolean equals(Object o) {
    if (o instanceof FieldTypeNode oF)  {
      if (!oF.fieldName.equals(this.fieldName)){
        return false;
      }
      return oF.fieldType.equals(this.fieldType);
    } else {
      return false;
    }
  }
  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    sb.append(fieldName.toString()).append(" ");
    sb.append(fieldType.toString());
    sb.append(")");
    return sb.toString();
  }
}
