import java.util.ArrayList;

public class ProxyReturnClosure extends Closure{

  public final iType returnType;
  public ProxyReturnClosure(iType returnType, Environment methodEnv) {
    super(new BlockNode(new ArrayList<>(), new ArrayList<>()), methodEnv,null);
    this.returnType = returnType;
  }

}