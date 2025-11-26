import java.util.Map;

public class ProxyInstance extends ObjectInstance {
  iShape shape;
  public ProxyInstance(iVariable className, Map<iVariable, Location> fields, iShape shape) {
    super(className, fields);
    this.shape = shape;
  }

  @Override
  public iValue makeValueConfomredToFieldType(iValue value, CESKState cesk, iVariable fieldName) {
    iType expectedFieldType = ((ShapeNode)this.shape).getFieldType(fieldName);
    value = value.conforms(expectedFieldType, cesk);

    if (value instanceof ASTErrorNode) {
      cesk.control = value;
    }
    return this;
  }

  @Override
  public iValue conforms(iType type, CESKState cesk) {
    if (type instanceof NumberTypeNode){
      return new ASTErrorNode(this, "ProxyInstance does not match the expected type: " + type);
    } else if (!type.equals(this.shape)){
      return new ASTErrorNode(this, "ProxyInstance shape does not match the expected shape: " + type);
    } else {
      return this;
    }
  }

}
