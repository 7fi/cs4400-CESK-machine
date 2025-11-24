import java.util.Map;
import java.util.Optional;

// o-->x
public class FieldReference implements iExpression, iStepThrough {
  iVariable lhs;
  iVariable fieldName;

  FieldReference(iVariable lhs, iVariable fieldName) {
    this.lhs = lhs;
    this.fieldName = fieldName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return new FieldReference((iVariable)this.lhs.deepCopy(), (iVariable)this.fieldName.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  // Usages as determined by the transition table:

  // Section: Objects: Objects: Field Retrieval
  // Subsection(s): evaluate a field reference (object)
  //                evaluate a field reference (proxy)
  //                evaluate a field reference (failure)
  @Override
  public CESKState step(CESKState cesk) {
    iValue o = cesk.evaluateVar(this.lhs);

    if (!o.isObject()) {
      cesk.control = new ASTErrorNode(this, "Must be an object to reference field");
      return cesk;
    }

    ObjectInstance co = (ObjectInstance) o;
    if (!co.fields.containsKey(this.fieldName)) {
      cesk.control = new ASTErrorNode(this, "Object field not found");
      return cesk;
    }

    if (co instanceof ProxyInstance proxy) {
      Location loc = proxy.fields.get(this.fieldName);
      iValue val = cesk.store.get(loc);

      iType expectedFieldType = ((ShapeNode)proxy.shape).getFieldType(this.fieldName);
      iValue conformedValue = val.conforms(expectedFieldType, cesk);

      cesk.control = conformedValue;
      return cesk;

    } else {
      cesk.control = cesk.store.get(co.fields.get(this.fieldName));
      return cesk;
    }
  }

  @Override
  public iExpression incrementName() {
    return new FieldReference((iVariable) this.lhs.incrementName(), this.fieldName);
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " --> " + this.fieldName.toString() + ")";
  }


  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    iType shapeOfLhs = TVar.get(this.lhs);
    if(!(shapeOfLhs instanceof ShapeNode shape)){
      tcr.add(new ASTErrorNode(this, "shape of lhs unknown"));
      return Optional.empty();
    }
    iType thisFieldType = shape.getFieldType(this.fieldName);

    if(thisFieldType == null){
      tcr.add(new ASTErrorNode(this, "field type not found in shape"));
      return Optional.empty();
    }

    return Optional.of(thisFieldType);
  }
}
