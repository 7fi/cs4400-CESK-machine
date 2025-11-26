import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MethodCall implements iExpression, iStepThrough  {
  iVariable lhs;
  iVariable methodName;
  List<iVariable> variables;


  public MethodCall(iVariable lhs, iVariable methodName, List<iVariable> variables){
    this.lhs = lhs;
    this.methodName = methodName;
    this.variables = new ArrayList<>(variables);
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    // Don't validate method name at this point because it is undecidable
    ValidatorUtil.validateChildren(variables, env, vr);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public iASTNode deepCopy() {
    return new MethodCall((VariableNode) this.lhs.deepCopy(),
            (VariableNode)this.methodName.deepCopy(),
            new ArrayList<>(this.variables));
  }


  // Usages as determined by the transition table:

  // Section: Objects: Method Calls
  // Subsection(s): evaluate a method-call expression (object)
  //                 evaluate a method-call expression (proxy)
  //                evaluate a method-call expression (failure)
  //                returning from a proxied method call (success)
  //                returning from a proxied method call (failure)
  //
  @Override
  public CESKState step(CESKState cesk) {
    iValue objLHS = cesk.evaluateVar(this.lhs);
    if(!objLHS.isObject()){
      return this.setControlToError(cesk, "error occured in evaluating a variable in method call, and was not given an object");
    }

    ObjectInstance o = (ObjectInstance) objLHS;
    MethodNode m = (MethodNode) this.lookUpMethodOrSetError(o, methodName, cesk);
    if (m == null) {
      return cesk;
    }

    if(m.parameters.size() != variables.size()){
      return this.setControlToError(cesk, "different amount of params and variables");
    }


    MethodTypeNode methodType = null;
    if (o instanceof ProxyInstance proxy) {
      methodType = this.lookUpMethodTypeOrSetError(proxy, methodName, cesk);
      if (methodType == null) {
        return cesk;
      }
    }

    boolean isProxy = (o instanceof ProxyInstance);
    List<iValue> argValues = this.evaluateArguments(m, methodType, isProxy, cesk);
    if (argValues == null) {
      return cesk;
    }

    Environment methodEnv = this.buildMethodEnvironment(o, m, cesk);


    if (isProxy) {
      // Must push: closure on top of type frame (so type first)
      this.pushReturnTypeFrame(methodType, methodEnv, cesk);
    }

//    // push[cl, k]
    this.pushMethodClousre(m, methodEnv, cesk);
    return cesk;
  }
  private CESKState setControlToError(CESKState cesk, String message) {
    cesk.control = new ASTErrorNode(this, message);
    return cesk;
  }

  private <T> T setControlToErrorAndReturnNull(CESKState cesk, String message) {
    cesk.control = new ASTErrorNode(this, message);
    return null;
  }

  private iMethod lookUpMethodOrSetError(ObjectInstance o, iVariable methodName, CESKState cesk) {
    ClassNode c = (ClassNode) cesk.getEnvironment().classes.get(o.className);
    if(c.doesNotContainMethod(methodName)){
      return setControlToErrorAndReturnNull(cesk,"method name does not exist");
    }
    return c.getMethod(methodName);
  }

  private MethodTypeNode lookUpMethodTypeOrSetError(ProxyInstance proxy, iVariable methodName, CESKState cesk) {
    ShapeNode shape = ((ShapeNode) proxy.shape);
    MethodTypeNode methodType = (MethodTypeNode) shape.getMethodName(this.methodName);
    if (methodType == null) {
      return setControlToErrorAndReturnNull(cesk, "proxy: method type not found");
    }
    return methodType;
  }

  private List<iValue> evaluateArguments(MethodNode m, MethodTypeNode methodType, boolean isProxy, CESKState cesk) {
    ArrayList<iValue> argValues = new ArrayList<>();
    for (int i = 0; i < variables.size(); i++) {
      VariableNode var = (VariableNode) variables.get(i);
      iValue argVal = cesk.evaluateVar(var);

      if (isProxy) {
        iType expectedParam = methodType.parameters.get(i);
        argVal = argVal.conforms(expectedParam, cesk);

        if (argVal instanceof ASTErrorNode) {
          cesk.control = argVal;
          return null;
        }
      }

      argValues.add(argVal);
    }
    return argValues;
  }

  private Environment buildMethodEnvironment(ObjectInstance o, MethodNode m, CESKState cesk) {
    Environment methodEnv = new Environment();
    methodEnv.classes.putAll(cesk.getEnvironment().classes);

    // thisL = ...
    // s = [thisL = obj],...

    //s[xl* = v*]
    for(int i = 0; i < variables.size(); i++){
      // Put parameter into method environment
      VariableNode parami = (VariableNode) m.parameters.get(i);

      if ("this".equals(parami.name)){
        continue;
      }
      Location newLoc = methodEnv.put(parami);

      // get value of variable being passed in
      VariableNode variableNodeI = (VariableNode) this.variables.get(i);
      iValue newVal = cesk.evaluateVar(variableNodeI);

      // store corresponding parameters with the value passed in
      cesk.store.put(newLoc, newVal);
    }
    VariableNode thisvar = new VariableNode("this");
    methodEnv.put(thisvar);
    cesk.store.put(methodEnv.get(thisvar),o);
    return methodEnv;
  }

  private void pushReturnTypeFrame(MethodTypeNode methodType, Environment methodEnv, CESKState cesk) {
    iType rangeT = methodType.returnType;
    cesk.kontinuation.push(new ProxyReturnType(rangeT, methodEnv));
  }

  private void pushMethodClousre(MethodNode m, Environment methodEnv, CESKState cesk) {
    Closure closure = new Closure(new BlockNode(m.declarations, m.statements), methodEnv, m.finalExpression);
    cesk.kontinuation.push(closure);
    cesk.control = new Search();
  }



  // Usages as determined by the transition table:

  // Section: N/A
  // Subsection(s): N/A
  // Reason: only added to enforce setting the control to the rhs of a given expression
  public void searchTransition(CESKState cesk){
    cesk.control = this;
  }

  @Override
  public iExpression incrementName() {
    List<iVariable> variables = new ArrayList<>();
    for (iVariable var : this.variables){
      variables.add((iVariable) var.incrementName());
    }
    return new MethodCall((iVariable)this.lhs.incrementName(), this.methodName, variables);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    sb.append(this.lhs.toString());
    sb.append(" --> ");
    sb.append(this.methodName.toString());
    sb.append(" (");
    for (iVariable var : this.variables) sb.append(var.toString()).append(" ");
    sb.append("))");
    return sb.toString();
  }

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    iType shapeOfLhs = TVar.get(this.lhs);
    if(!(shapeOfLhs instanceof ShapeNode shape)){
      return tcr.insertErrorAndReturnEmpty(this, "shape of lhs unknown (in TVar)");
    }

    MethodTypeNode thisMethodShape = (MethodTypeNode) shape.getMethodName(this.methodName);

    if(thisMethodShape == null){
      return tcr.insertErrorAndReturnEmpty(this, "method shape unknown");
    }

    if(thisMethodShape.parameters.size() != this.variables.size()){
      return tcr.insertErrorAndReturnEmpty(this, "number of parameters mismatch");
    }

    // check the method shapes are equal
    for (int i = 0; i < thisMethodShape.parameters.size(); i++) {
      iType Tm_i = thisMethodShape.parameters.get(i);
      iType TVarA_i = TVar.get(this.variables.get(i));

      if (!Tm_i.equals(TVarA_i)) {
        return tcr.insertErrorAndReturnEmpty(this, "given field type \"" + Tm_i + "\" doesn't match expected method param type \"" + TVarA_i + "\"");
      }
    }

    iType Tm_r = thisMethodShape.returnType;
    return Optional.of(Tm_r);
  }

}

