import java.util.Map;
import java.util.Optional;

public abstract class BinaryOp implements iExpression, iStepThrough {
  iVariable lhs;
  iVariable rhs;
  BinaryOp(iVariable lhs, iVariable rhs) {
    this.lhs = lhs;
    this.rhs = rhs;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    lhs.validate(env, vr);
    rhs.validate(env, vr);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  public CESKState step(CESKState cesk) {
    cesk.control = this.evaluate(cesk);
    return cesk;
  }

  public abstract iValue evaluate(CESKState csk);

  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar,  TypeCheckResult tcr) {
    if(TVar.get(this.lhs) instanceof NumberTypeNode && TVar.get(this.rhs) instanceof NumberTypeNode){
      return Optional.of(new NumberTypeNode());
    } else {
      tcr.add(new ASTErrorNode(this, "Type error: binary operation failed type checker"));
      return Optional.empty(); // False
    }
  }

}