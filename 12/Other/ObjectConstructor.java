import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;


public class ObjectConstructor implements iExpression, iStepThrough {
  iVariable className;
  List<iVariable> variables;

  public ObjectConstructor(iVariable className, List<iVariable> variables) {
    this.className = className;
    this.variables = new ArrayList<>(variables);
  }

  @Override
  public iASTNode deepCopy() {
    return new ObjectConstructor(this.className, new ArrayList<>(this.variables));
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    if(old2New.containsKey(this.className)) {
      this.className = old2New.get(this.className);
    }
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
    ValidatorUtil.validateChildren(this.variables, env, vr);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(new ");
    sb.append(this.className.toString());
    sb.append("(");
    for (iVariable var : this.variables) sb.append(var.toString()).append(" ");
    sb.append("))");
    return sb.toString();
  }


  @Override
  public CESKState step(CESKState cesk) {
    Environment env = cesk.getEnvironment();
    //(new C (...))

    ClassNode classToBeConstructed = (ClassNode) env.classes.get(this.className);

    // class C does not have the same number of fields as x* has elements
    if(this.variables.size() != (classToBeConstructed.fields.size())) {
      cesk.control = new ASTErrorNode(this, "mismatch in param amount in object constructor");
      return cesk;
    }
    Map<iVariable, Location> fields =
            makeFieldToLocationMapping(classToBeConstructed, cesk);

    iValue obj = new ObjectInstance(this.className, fields);
    boolean typed = classToBeConstructed.shape instanceof ShapeNode;
    if(typed) {
      obj = obj.conforms(classToBeConstructed.shape, cesk);
    }
    cesk.control = obj;
    return cesk;

  }

  private Map<iVariable, Location> makeFieldToLocationMapping(
                                    ClassNode classToBeConstructed, CESKState cesk) {
    Map<iVariable, Location> fieldsToLocation = new HashMap<>();
    List<iVariable> classFieldNames = classToBeConstructed.fields;
    for (int i = 0; i < classFieldNames.size(); i++) {
      iValue val = cesk.evaluateVar(this.variables.get(i));
      Location l = new Location();
      cesk.store.put(l, val);
      fieldsToLocation.put(classFieldNames.get(i), l);
    }
    return fieldsToLocation;
  }

  @Override
  public iExpression incrementName() {
    List<iVariable> variables = new ArrayList<>();
    for (iVariable var : this.variables){
      variables.add((iVariable) var.incrementName());
    }
    return new ObjectConstructor(this.className, variables);
  }

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    ShapeNode S = (ShapeNode) SClasses.get(this.className);

    if (this.variables.size() != S.fieldTypes.size()) {
      tcr.add(new ASTErrorNode(this, "object constructor: different amounts of variables and fields"));
      return Optional.empty();
    }

    // type checks fields
    for (int i = 0; i < this.variables.size(); i++){
      FieldTypeNode ftn = (FieldTypeNode) S.fieldTypes.get(i);
      iType Tfi = TVar.get(this.variables.get(i));
      if (!(ftn.fieldType.equals(Tfi))) {
        tcr.add(new ASTErrorNode(this, "mismatch in param amount in object constructor"));
        return Optional.empty();
      }
    }

    // Guaranteed to get back an object with shape S
//    System.err.println(S + " obj " + this.toString());
    return Optional.of(S);
  }
}
