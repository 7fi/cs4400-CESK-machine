import java.util.Map;

public class ProxyInstance extends ObjectInstance {
  iShape shape;
  public ProxyInstance(iVariable className, Map<iVariable, Location> fields, iShape shape) {
    super(className, fields);
    this.shape = shape;
  }
}
