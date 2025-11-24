public class ProxyReturnClosure extends Closure{

  public final iType returnType;
  public ProxyReturnClosure(iType returnType, Environment methodEnv) {
    super(null, methodEnv,null);
    this.returnType = returnType;
  }

}