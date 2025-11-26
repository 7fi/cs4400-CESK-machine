import java.util.ArrayList;

public class ProxyReturnType extends Closure{

  public final iType returnType;
  public ProxyReturnType(iType returnType, Environment methodEnv) {
    super(new BlockNode(new ArrayList<>(), new ArrayList<>()), methodEnv,null);
    this.returnType = returnType;
  }

}