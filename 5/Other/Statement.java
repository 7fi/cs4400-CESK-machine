import jfkbits.LispParser;

public interface Statement extends ASTNode {
    void searchTransition(CESKState cesk);
    CESKState transition(CESKState state, GoodNumber goodNumber);
}
