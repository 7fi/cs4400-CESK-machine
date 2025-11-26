import java.util.Map;
import java.util.Optional;

// o-->f = x
public class FieldAssignment extends AssignmentNode {
  iVariable fieldName;

  public FieldAssignment(iVariable lhs, iVariable fieldName, iExpression rhs) {
    super(lhs, rhs);
    this.fieldName = fieldName;
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    iType lhsShape = TVar.get(lhs);
    if (!(lhsShape instanceof ShapeNode)){
      return tcr.insertErrorAndReturnEmpty(this, "tvar.get(lhs) was not a shape");
    }

    iType T_f = ((ShapeNode)lhsShape).getFieldType(this.fieldName);
    Optional<iType> T_exp = this.rhs.typeCheck(SClasses, TVar, tcr);
    if (T_f == null) {
      return tcr.insertErrorAndReturnEmpty(this, "type of field unknown");
    }

    if (!T_f.equals(T_exp.get())) {
      return tcr.insertErrorAndReturnEmpty(this, "unexpected field or expression type");
    }

    return Optional.of(T_f); // shouldn't ever use T

  }


  // Usages as determined by the transition table:

  // Section: Objects: Field Mutation Statement
  // Subsection(s): execute a field assignment (object)
  //                execute a field assignment (proxy)
  //                execute a field assignment (failure)
  @Override
  public CESKState transition(CESKState cesk) {
    iValue value = (iValue) cesk.control;
    ObjectInstance obj = (ObjectInstance) cesk.evaluateVar(this.lhs);
    if(!obj.isObject()){
      cesk.control = new ASTErrorNode(this, "expected an object to assign a field to");
      return cesk;
    }

    cesk.control = new Search();
    cesk.getCurrentClosure().statements.remove(0);
    value = obj.makeValueConfomredToFieldType(value, cesk, fieldName);
    if (value instanceof ASTErrorNode) {
      return cesk;
    }
    obj.assignField(cesk, (VariableNode) this.fieldName, value);

    return cesk;
  }

  @Override
  public iASTNode deepCopy() {
    return new FieldAssignment((iVariable) lhs.deepCopy(), (iVariable) fieldName.deepCopy(),
            (iExpression) rhs.deepCopy());
  }

  @Override
  public String toString() {
    return "(" + this.lhs.toString() + " --> " + this.fieldName.toString() + " = " + this.rhs.toString() + ")";
  }
}
