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
  //                TODO: evaluate a method-call expression (proxy)
  //                evaluate a method-call expression (failure)
  //                TODO: returning from a proxied method call (success)
  //                TODO: returning from a proxied method call (failure)
  //
  @Override
  public CESKState step(CESKState cesk) {
    if(!cesk.evaluateVar(this.lhs).isObject()){
      cesk.control = new ASTErrorNode(this, "error occured in evaluating a variable in method call, and was not given an object");
      return cesk;
    }

    ObjectInstance o = (ObjectInstance) cesk.evaluateVar(this.lhs);
    ClassNode c = (ClassNode) cesk.getEnvironment().classes.get(o.className);
    if(c.doesNotContainMethod(methodName)){
      cesk.control = new ASTErrorNode(this, "method name does not exist");
      return cesk;
    }

    MethodNode m = (MethodNode) c.getMethod(methodName);
    if(m.parameters.size() != variables.size()){
      cesk.control = new ASTErrorNode(this, "different amount of params and variables");
      return cesk;
    }

    boolean isProxy = (o instanceof ProxyInstance);
    MethodTypeNode methodType = null;
    if (isProxy) {
      ShapeNode shape = ((ShapeNode) ((ProxyInstance) o).shape);
      methodType = (MethodTypeNode) shape.getMethodName(this.methodName);

      if (methodType == null) {
        cesk.control = new ASTErrorNode(this, "proxy: method type not found");
        return cesk;
      }
    }

    // Evaluate args
    List<iValue> argValues = new ArrayList<>();
    for (int i = 0; i < variables.size(); i++) {
      VariableNode var = (VariableNode) variables.get(i);
      iValue argVal = cesk.evaluateVar(var);

      if (isProxy) {
        iType expectedParam = methodType.parameters.get(i);
        argVal = argVal.conforms(expectedParam, cesk);

        if (argVal instanceof ASTErrorNode) {
          cesk.control = argVal;
          return cesk;
        }
      }

      argValues.add(argVal);
    }

    // after
    cesk.control = new Search();

    Environment methodEnv = new Environment();
    methodEnv.classes.putAll(cesk.getEnvironment().classes);

    // thisL = ...
    // s = [thisL = obj],...

//    System.err.println(methodEnv);

    //s[xl* = v*]
    for(int i = 0; i < variables.size(); i++){
      // Put parameter into method environment
      VariableNode parami = (VariableNode) m.parameters.get(i);

      if ("this".equals(parami.name)){
        continue;
      }
      Location newLoc = methodEnv.put(parami);
      //System.err.println(methodEnv);


      // get value of variable being passed in
      VariableNode variableNodeI = (VariableNode) this.variables.get(i);
      iValue newVal = cesk.evaluateVar(variableNodeI);

      // store corresponding parameters with the value passed in
      cesk.store.put(newLoc, newVal);
    }
    VariableNode thisvar = new VariableNode("this");
    methodEnv.put(thisvar);
    cesk.store.put(methodEnv.get(thisvar),o);

    if (isProxy) {
      // Must push: closure on top of type frame
      iType rangeT = methodType.returnType;
      cesk.kontinuation.push(new ProxyReturnClosure(rangeT, methodEnv));
    }
//    cesk.kontinuation.push(new Closure(new BlockNode(new ArrayList<>(),
//            new ArrayList<>()), cesk.getEnvironment(), rangeT));
//
//    // push[cl, k]
    Closure closure = new Closure(new BlockNode(m.declarations, m.statements), methodEnv, m.finalExpression);
    cesk.kontinuation.push(closure);

    return cesk;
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
      tcr.add(new ASTErrorNode(this, "shape of lhs unknown (in TVar)"));
      return Optional.empty();
    }

    MethodTypeNode thisMethodShape = (MethodTypeNode) shape.getMethodName(this.methodName);

    if(thisMethodShape == null){
      tcr.add(new ASTErrorNode(this, "method shape unknown"));
      return Optional.empty();
    }

    if(thisMethodShape.parameters.size() != this.variables.size()){
      tcr.add(new ASTErrorNode(this, "number of parameters mismatch"));
      return Optional.empty();
    }

    // check the method shapes are equal
    for (int i = 0; i < thisMethodShape.parameters.size(); i++) {
      iType Tm_i = thisMethodShape.parameters.get(i);
      iType TVarA_i = TVar.get(this.variables.get(i));

      if (!Tm_i.equals(TVarA_i)) {
        tcr.add(new ASTErrorNode(this, "given field type \"" + Tm_i + "\" doesn't match expected method param type \"" + TVarA_i + "\""));
        return Optional.empty();
      }
    }

    iType Tm_r = thisMethodShape.returnType;
    return Optional.of(Tm_r);
  }

}

