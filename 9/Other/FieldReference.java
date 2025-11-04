import java.util.Map;
import java.util.Optional;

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

  @Override
  public CESKState step(CESKState cesk) {
    iValue o = cesk.evaluateVar(this.lhs);

    if (!o.isObject()) {
      cesk.control = new ASTErrorNode(this, "Must be an object to reference field");
      return cesk;
    }

    ObjectInstance co = (ObjectInstance) o;
   // System.err.print(cesk.getEnvironment().toString());
    if (!co.fields.containsKey(this.fieldName)) {
      cesk.control = new ASTErrorNode(this, "Object field not found");
      return cesk;
    }
    cesk.control = cesk.store.get(co.fields.get(this.fieldName));
   // System.err.println("Got Field:" + this.fieldName + " " + cesk.control);

    return cesk;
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
