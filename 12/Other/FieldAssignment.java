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
    if (!(lhsShape instanceof ShapeNode lhsShapeNode)){
      tcr.add(new ASTErrorNode(this, "tvar.get(lhs) was not a shape"));
      return Optional.empty();
    }

    iType T_f = lhsShapeNode.getFieldType(this.fieldName);
    Optional<iType> T_exp = this.rhs.typeCheck(SClasses, TVar, tcr);
    if (T_f == null) {
      tcr.add(new ASTErrorNode(this, "type of field unknown"));
      return Optional.empty();
    }

    if (!T_f.equals(T_exp.get())) {
      tcr.add(new ASTErrorNode(this, "unexpected field or expression type"));
      return Optional.empty();
    }

    return Optional.of(T_f); // shouldn't ever use T

  }


  // Usages as determined by the transition table:

  // Section: Objects: Field Mutation Statement
  // Subsection(s): execute a field assignment (object)
  //                TODO: execute a field assignment (proxy)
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

    if (obj instanceof ProxyInstance proxy) {
      iType expectedFieldType = ((ShapeNode)proxy.shape).getFieldType(this.fieldName);
      value = value.conforms(expectedFieldType, cesk);

      if (value instanceof ASTErrorNode) {
        cesk.control = value;
        return cesk;
      }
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
