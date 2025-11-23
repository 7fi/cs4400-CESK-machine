import java.util.Map;

public class ProxyInstance extends ObjectInstance {
  iShape shape;
  public ProxyInstance(iVariable className, Map<iVariable, Location> fields, iShape shape) {
    super(className, fields);
    this.shape = shape;
  }

  @Override
  public iValue conforms(iType type, CESKState cesk) {
    if (type instanceof NumberTypeNode){
      return new ASTErrorNode(this, "ProxyInstance does not match the expected type: " + type.toString());
    } else if (!type.equals(this.shape)){
      return new ASTErrorNode(this, "ProxyInstance shape does not match the expected shape: " + type.toString());
    }
    return this;
  }
}
