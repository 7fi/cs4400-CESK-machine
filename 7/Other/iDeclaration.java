public interface iDeclaration extends iASTNode{
  CESKState transition(CESKState cesk, iValue value);
}
