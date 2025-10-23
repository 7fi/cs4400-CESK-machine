import jfkbits.LispParser;

public interface iStatement extends iASTNode {
    void searchTransition(CESKState cesk);
    CESKState transition(CESKState state, iValue val);
}
