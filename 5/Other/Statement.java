import jfkbits.LispParser;

public interface Statement extends ASTNode {
    CESKState transition(CESKState state, GoodNumber goodNumber);
}
