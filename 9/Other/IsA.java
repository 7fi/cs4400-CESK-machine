import java.util.Map;
import java.util.Optional;

public class IsA implements iExpression,iStepThrough {

  iVariable lhs;
  iVariable className;
  public IsA(iVariable lhs, iVariable className){
    this.lhs = lhs;
    this.className = className;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    ValidatorUtil.hasUndeclaredVariableError(className, env, vr);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {
    if(old2New.containsKey(this.className)) {
      this.className = old2New.get(this.className);
    }
  }

  @Override
  public iASTNode deepCopy() {
    return new IsA((iVariable) lhs.deepCopy(),  (iVariable) className.deepCopy());
  }

  @Override
  public CESKState step(CESKState cesk) {
    iValue lhs = cesk.evaluateVar(this.lhs);
    if (!lhs.isObject()){
      cesk.control = new GoodNumber(1.0);
      return cesk;
    }
    ObjectInstance co = (ObjectInstance) lhs;
    if(co.className.equals(this.className)){
      cesk.control = new GoodNumber(0.0);
    } else {
      cesk.control = new GoodNumber(1.0);
    }
    return cesk;
  }

  @Override
  public iExpression incrementName() {
    return new IsA((iVariable) this.lhs.incrementName(), (iVariable) this.className);
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " isa "+ this.className.toString() + ")";
  }

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr){
    iShape Sc = SClasses.get(this.className);
    iType So = TVar.get(this.lhs);

    if (Sc == null) {
      tcr.add(new ASTErrorNode(this, "shape of class unknown"));
      return Optional.empty();
    }

    if(!(So instanceof ShapeTypeNode)){
      tcr.add(new ASTErrorNode(this, "shape of given object unknown"));
      return Optional.empty();
    }

    return Optional.of(new NumberTypeNode());
  }
}
