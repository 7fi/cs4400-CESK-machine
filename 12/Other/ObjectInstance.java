import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ObjectInstance implements iValue {
  public iVariable className;
  public Map<iVariable, Location> fields;

  public ObjectInstance(iVariable className, Map<iVariable, Location> fields) {
    this.className = className;
    this.fields = fields;
  }

  @Override
  public boolean isGoodNumber() {
    return false;
  }

  @Override
  public boolean isObject() {
    return true;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public CESKState step(CESKState cesk) {
    if(cesk.getCurrentClosure() instanceof ProxyReturnClosure prxcls){
      iValue conformed = this.conforms(prxcls.returnType, cesk);
      cesk.kontinuation.pop();
      cesk.control = conformed;
      return cesk;
    }

    if (cesk.closureStatementsAreMt()
            && cesk.closeureDeclerationsAreMt()
            && cesk.getCurrentClosure().finalExpression != null){
      // This should only be possible in the final state
//      System.err.println("Popping in class object");
//      cesk.kontinuation.pop();
      return cesk;
    }

    // no step function for proxyinstance: this is safe to cast, since w/ java we don't 'destory'
    // the fact that this could be a proxyinstance. for example in fieldaccess, we are able to check
    // if the value we have been giving in transition(..) is instanceof proxyinstance
    ObjectInstance objectInstance = (ObjectInstance) cesk.control;
    // DECLARATION LOGIC
    if (!cesk.closeureDeclerationsAreMt()){
      return cesk.getCurrentClosure().declarations.get(0).transition(cesk, objectInstance);
    }

    // STATEMENT LOGIC
    return cesk.getCurrentClosure().statements.get(0).transition(cesk, objectInstance);
  }

  @Override
  public iValue conforms(iType type, CESKState cesk) {
    if (type instanceof NumberTypeNode){
      return new ASTErrorNode(this, "ObjectInstance does not match the expected type: " + type.toString());
    } else {
      // first order check that objectVal matches field type (which is now a shape)
      // if so, replace in the store the objectVal with a proxy val instead...
      boolean passesFirstOrderCheck = firstOrderCheck((ShapeNode) type, cesk);
      if (passesFirstOrderCheck) {
        return new ProxyInstance(this.className, this.fields, (ShapeNode) type);
      }
    }

    return new ASTErrorNode(this, "Object instance did not pass first order check");
  }

  // 1st first order check bullet: the field names in the object and the field names in S have to be the same sets;
  private boolean fieldNameSetEquality(ShapeNode shapeToConformTo) {
    Set<iVariable> classFieldNamesSet = new HashSet<>(this.fields.keySet());
    Set<iVariable> shapeFieldNamesSet = new HashSet<>();
    for(iFieldType ftn: shapeToConformTo.fieldTypes){
      shapeFieldNamesSet.add(((FieldTypeNode)ftn).fieldName);
    }
    // classFieldNamesSet.size() == shapeFieldNamesSet.size() && classFieldNamesSet.containsAll(shapeFieldNamesSet)
    return classFieldNamesSet.equals(shapeFieldNamesSet);
  }

  // 2nd first order check bullet field values in constructor need to type match the shape
  private Boolean fieldValueTypeCheck(ShapeNode shapeToConformTo, CESKState cesk){
    Set<iVariable> shapeFieldNamesSet = new HashSet<>();
    for(iFieldType ftn: shapeToConformTo.fieldTypes){
      shapeFieldNamesSet.add(((FieldTypeNode)ftn).fieldName);
    }
    List<iFieldType> shapeFieldTypes = shapeToConformTo.fieldTypes;

    for(iFieldType fieldTypeNode: shapeFieldTypes){
      Location locOfIthField = fields.get(((FieldTypeNode)fieldTypeNode).fieldName);
      iValue val = cesk.store.get(locOfIthField);

      iType fieldType = ((FieldTypeNode)fieldTypeNode).fieldType;

      iValue valueConformed = val.conforms(fieldType, cesk);
      if (valueConformed instanceof ASTErrorNode) {
        return false;
      }
    }
    return true;
  }

  //3rd step: the method names in obj’s class and the method names in S have to be the same sets;
  private boolean methodNameSetEquality(ShapeNode shapeToConformTo, CESKState cesk){
    ClassNode objClass = (ClassNode) cesk.getEnvironment().classes.get(this.className);
    Set<iVariable> classMethodNamesSet = new HashSet<>();
    for(iMethod method: objClass.methods){
      classMethodNamesSet.add(((MethodNode) method).methodName);
    }

    Set<iVariable> shapeMethodNamesSet = new HashSet<>();
    for(iMethodType method: shapeToConformTo.methodTypes){
      shapeMethodNamesSet.add(((MethodTypeNode)method).methodName);
    }

    return classMethodNamesSet.equals(shapeMethodNamesSet);
  }


  // 4th step: if so, method m in obj’s class must have as many parameters as the signature of m
  // in S.
  private boolean methodParameterNumberEquality(ShapeNode shapeToConformTo, CESKState cesk){
    ClassNode objClass = (ClassNode) cesk.getEnvironment().classes.get(this.className);

    Map<iVariable, MethodNode> classMethods = new HashMap<>();
    for (iMethod m : objClass.methods) {
      MethodNode mn = (MethodNode) m;
      classMethods.put(mn.methodName, mn);
    }
    Map<iVariable, MethodTypeNode> shapeMethods = new HashMap<>();
    for (iMethodType mt : shapeToConformTo.methodTypes) {
      MethodTypeNode mtn = (MethodTypeNode) mt;
      shapeMethods.put(mtn.methodName, mtn);
    }

    for (Map.Entry<iVariable, MethodNode> entry : classMethods.entrySet()) {
      iVariable methodName = entry.getKey();
      MethodNode classMethod = entry.getValue();

      MethodTypeNode expectedType = shapeMethods.get(methodName);
      if (classMethod.parameters.size() != expectedType.parameters.size()) {
        return false;
      }
    }

    return true;
  }


  public boolean firstOrderCheck(ShapeNode shape, CESKState cesk) {
    if (!fieldNameSetEquality(shape)){
      cesk.control = new ASTErrorNode(this, "failed first check in first order check: fieldname " +
              "set was not equal");
      return false;
    }
    if (!fieldValueTypeCheck(shape, cesk)){
      cesk.control = new ASTErrorNode(this, "failed second check in first order check:field value" +
              " mismatch");
      return false;
    }

    if (!methodNameSetEquality(shape, cesk)) {
      cesk.control = new ASTErrorNode(this,
              "failed third check in first order check: method name set inequality");
      return false;
    }

    if (!methodParameterNumberEquality(shape, cesk)) {
      cesk.control = new ASTErrorNode(this, "failed fourth check in first order check:method " +
              "parameter count mismatch");
      return false;
    }

    return true;
  }

  public void assignField(CESKState cesk, VariableNode field, iValue val){
    if(!fields.containsKey(field)){
      cesk.control = new ASTErrorNode(this, "Field assignment field not found");
      return;
    }

    Location fieldLocation = fields.get(field);
    cesk.store.put(fieldLocation, val);
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    // not possible to validate a classobject, we know its well formed
  }

  @Override
  public iASTNode deepCopy() {
    return new ObjectInstance(this.className, this.fields);
  }


  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("<object ");
    sb.append(className);
    sb.append(" {");

    List<iVariable> names = new ArrayList<>(fields.keySet());
    names.sort((a, b) -> a.toString().compareTo(b.toString()));

    for (int i = 0; i < names.size(); i++) {
      iVariable name = names.get(i);
      Location loc = fields.get(name);
      sb.append(name.toString());
      sb.append(" -> ");
      sb.append(loc.toString());
      if (i < names.size() - 1) {
        sb.append(", ");
      }
    }

    sb.append("}>");
    return sb.toString();
  }

}
