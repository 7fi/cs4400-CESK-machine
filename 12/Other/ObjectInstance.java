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
    if (cesk.closureStatementsAreMt()
            && cesk.closeureDeclerationsAreMt()
            && cesk.getCurrentClosure().finalExpression != null){
      // This should only be possible in the final state
//      System.err.println("Popping in class object");
//      cesk.kontinuation.pop();
      return cesk;
    }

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
      firstOrderCheck((ShapeNode) type, cesk);
    }
    return new ProxyInstance(this.className, this.fields, (ShapeNode) type);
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

  private boolean methodNameSetEquality(ClassNode classToBeConstructed, CESKState cesk){
    Set<iVariable> methodNamesSet = new HashSet<>(classToBeConstructed.fields);
    for(iMethodType fmn: ((ShapeNode)classToBeConstructed.shape).methodTypes){
      shapeMethodNamesSet.add(((MethodTypeNode)fmn).methodName);
    }
    Set<iVariable> shapeMethodNamesSet = new HashSet<>();
    for(iMethodType fmn: ((ShapeNode)classToBeConstructed.shape).methodTypes){
      shapeMethodNamesSet.add(((MethodTypeNode)fmn).methodName);
    }

    if(classFieldNamesSet.equals(shapeMethodNamesSet)) {
      cesk.control = new ASTErrorNode(this, "mismatch in field names");
      return false;
    }
    return true;


    return true;
  }


  public boolean firstOrderCheck(ShapeNode classToBeConstructed, CESKState cesk) {

    //TODO check that the value conforms to the shape...
    // field names in class and field names in shape need to (set) match
    if (!fieldNameSetEquality(classToBeConstructed)){
      // put error message here
      return false;
    }
    if (!fieldValueTypeCheck(((ShapeNode)classToBeConstructed.shape), cesk)){
      return false;
    }

    if (!methodNameSetEquality(classToBeConstructed, cesk)) {
      return false;
    }


    // (def one 1.0)
    // new C (1.0 (shape...))
    // C (x y) (Number Shape...)
    // field values in constructor need to type match the shape



    // methods names in obj and method names in class, same set
    // for each method NAME m: # of paremters match in both class and shape
    return false;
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
}
