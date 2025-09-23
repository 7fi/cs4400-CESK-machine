import java.util.ArrayList;
import java.util.List;

public class xcsk {

  public static void main(String[] args) {
    Program AST = xparse.parse();
    if (AST == null) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }
    CSKState csk = load(AST);
    while (!csk.isFinal() && !(csk.control instanceof ErrorNode)){
      csk = transition(csk);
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
      if (statement instanceof Assignment assignment) {
        csk.control = (Assignment) assignment.rhs;
        return csk;
      }


      if (statement instanceof  While0 while0) {
        csk.control = (While0) while0.condition;
        return csk;
      }

      if (statement instanceof If0 if0) {
        csk.control = (If0) if0.condition;
        return csk;
      }

      if (statement instanceof Block block) {
        csk.statements.remove(0);
        List<Statement> statements = new ArrayList<>(block.statements);
        statements.addAll(csk.statements);
        csk.statements = statements;
        return csk;
      }

      csk.runtimeError();
      return csk;
    }


    if (csk.control instanceof GoodNumber) {
      // value for right-hand side of assignment
      if (!csk.statements.isEmpty() && csk.statements.get(0) instanceof Assignment statement) {

        csk.storeVar(statement.lhs, (GoodNumber) csk.control);
        csk.statements.remove(0);
        csk.control = new Search();
      }

      // decide whether to run while loop (positive/negative)
      // while
      GoodNumber goodNumber = ((GoodNumber) csk.control);
      if (!csk.statements.isEmpty() && csk.statements.get(0) instanceof While0 s) {
        csk.control = new Search();
        if(goodNumber.value == 0){ // true
          List<Statement> statements = new ArrayList<>();
          statements.add(s.body);
          statements.addAll(csk.statements);
          csk.statements = statements;
        }else { // false
          csk.statements.remove(0);
        }
        return csk;
      }

      // conditionals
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
    if (csk.control instanceof Variable) {
      GoodNumber val = csk.evaluateVar((Variable) csk.control);
      csk.control = val;
      return csk;
    }


    // Evaluate an addition (success/fail)
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("+")) {
      BinaryOp op = (BinaryOp) csk.control;
      csk.control = new GoodNumber(csk.evaluateVar(op.lhs).value + csk.evaluateVar(op.rhs).value);
    }

    // Evaluate a division (success/ fail div by 0/ fail)
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("/")) {
      BinaryOp op = (BinaryOp) csk.control;
      if(csk.evaluateVar(op.rhs).value != 0){
        csk.control = new GoodNumber(csk.evaluateVar(op.lhs).value / csk.evaluateVar(op.rhs).value);
      } else { // divide by zero
        System.out.print("\"run-time error\"");
        System.exit(1);
      }
    }

    // Evaluate a comparison
    if (csk.control instanceof BinaryOp && ((BinaryOp) csk.control).operator.equals("==")) {
      BinaryOp op = (BinaryOp) csk.control;
      if(csk.evaluateVar(op.lhs).value == csk.evaluateVar(op.rhs).value){
        csk.control = new GoodNumber(0);
      } else {
        csk.control = new GoodNumber(1);
      }
    }


    return new CSKState();
  }


  public static CSKState load(Program AST){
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
