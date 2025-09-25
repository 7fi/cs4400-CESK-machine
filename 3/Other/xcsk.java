import java.util.ArrayList;
import java.util.List;

public class xcsk {

  public static void main(String[] args) {
    Program AST = xparse.parse();
    if (AST == null) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }

    // limit for while loop
    Integer tickCount = Integer.MAX_VALUE;
    CSKState csk = load((ProgramNode) AST);
    while (!csk.isFinal() && !(csk.control instanceof ErrorNode && tickCount >= 0)) {
      csk = transition(csk);
      tickCount--;
    }
    if (tickCount == 0) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }
    unload(csk);
  }

  public static CSKState transition(CSKState csk){
    // assignment statements
    if (csk.control instanceof Search){
      // search ends with a return expression
      if(csk.statements.isEmpty()){
        csk.control = csk.finalExpression;
        return csk;
      }

      // search ends with rhs of assignment
      Statement statement = csk.statements.get(0);
      if (statement instanceof AssignmentNode assignment) {
        csk.control = assignment.rhs;
        return csk;
      }

      if (statement instanceof  While0 while0) {
        csk.control = while0.condition;
        return csk;
      }

      if (statement instanceof If0 if0) {
        csk.control = if0.condition;
        return csk;
      }

      if (statement instanceof BlockNode block) {
        csk.statements.remove(0);
        List<Statement> statements = new ArrayList<>(block.statements);
        statements.addAll(csk.statements);
        csk.statements = statements;
        return csk;
      }

      csk.runtimeError();
      return csk;
    }

    if (csk.control instanceof GoodNumber goodNumber) {
      // value for right-hand side of assignment
      if (!csk.statements.isEmpty() && csk.statements.get(0) instanceof AssignmentNode statement) {

        csk.storeVar((VariableNode) statement.lhs, (GoodNumber) csk.control);
        csk.statements.remove(0);
        csk.control = new Search();
        return csk;
      }

      // decide whether to run while loop (positive/negative)
      // while
      if (!csk.statements.isEmpty() && csk.statements.get(0) instanceof While0 s) {
        csk.control = new Search();
        if(goodNumber.value == 0){ // true
          List<Statement> statements = new ArrayList<>();
          statements.add((BlockNode) s.body);
          statements.addAll(csk.statements);
          csk.statements = statements;
        }else { // false
          csk.statements.remove(0);
        }
        return csk;
      }


      // if
      if (!csk.statements.isEmpty() && csk.statements.get(0) instanceof If0 s) {
        csk.control = new Search();
        List<Statement> statements = new ArrayList<>();
        csk.statements.remove(0); // remove if branch

        if(goodNumber.value == 0){ // true
          statements.add(s.thenBlock);
        }else { // false
          statements.add(s.elseBlock);
        }
        statements.addAll(csk.statements);
        csk.statements = statements;
        return csk;
      }


    }

    // expressions
    // Evaluate a variable (success/fail)
    if (csk.control instanceof VariableNode) {
      GoodNumber val = csk.evaluateVar((VariableNode) csk.control);
      csk.control = val;
      return csk;
    }


    // Evaluate an addition (success/fail)
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("+")) {
      BinaryOp op = (BinaryOp) csk.control;
      csk.control = new GoodNumber(csk.evaluateVar((VariableNode) op.lhs).value + csk.evaluateVar((VariableNode) op.rhs).value);
    }

    // Evaluate a division (success/ fail div by 0/ fail)
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("/")) {
      BinaryOp op = (BinaryOp) csk.control;
      if(csk.evaluateVar((VariableNode) op.rhs).value != 0){
        csk.control = new GoodNumber(csk.evaluateVar((VariableNode) op.lhs).value / csk.evaluateVar((VariableNode) op.rhs).value);
      } else { // divide by zero
        System.out.print("\"run-time error\"");
        System.exit(1);
      }
    }

    // Evaluate a comparison
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("==")) {
      BinaryOp op = (BinaryOp) csk.control;
      if(csk.evaluateVar((VariableNode) op.lhs).value == csk.evaluateVar((VariableNode) op.rhs).value){
        csk.control = new GoodNumber(0);
      } else {
        csk.control = new GoodNumber(1);
      }
    }


    return csk;
  }


  public static CSKState load(ProgramNode AST){
    return new CSKState(AST);
  }

  public static void unload(CSKState csk){
    if(csk.isFinal() && csk.control instanceof GoodNumber g){
      System.out.print(Double.toString(g.value));
    } else {
      System.out.print("\"run-time error\"");
    }
  }
}
