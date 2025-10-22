import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import jfkbits.Atom;
import jfkbits.ExprList;
import jfkbits.LispParser;
import jfkbits.LispParser.Expr;
import jfkbits.LispTokenizer;

public class xparse {
  static List<ErrorNode> errors = new ArrayList<>();

  public static Program parse() {

    try {
      String str = parseInput();
      LispParser parser = constructParser(str);
      LispParser.Expr example = parser.parseExpr();
      Program AST = parseProgram(example);

      if (!errors.isEmpty()) {

        System.out.print("\"parser error\"");

//        for (ErrorNode error : errors) {
//          System.err.println(error);
//        }

        System.exit(1);
      }
      return AST;

    } catch (LispParser.ParseException | IOException e) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }

    return new ErrorNode("unable to parse", new Expr() {});
  }

  private static String parseInput() throws IOException {
    return new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
  }

  private static LispParser constructParser(String str) {
    LispTokenizer tzr = new LispTokenizer(str);
    return new LispParser(tzr);
  }

  // Program ::= (Class^* Declaration^* Statement^* Expression)
  private static Program parseProgram(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      ErrorNode err = new ErrorNode("Program must be list", expr);
      errors.add(err);
      return err;
    }
    if (list.isEmpty()) {
      ErrorNode err = new ErrorNode("Empty program", expr);
      errors.add(err);
      return err;
    }

    List<Class> classes = getClasses(0, list);
    List<Declaration> declarations = getDeclarations(classes.size(),list);
    List<Statement> statements = getStatements(classes.size()+ declarations.size(), list.size() -1,
            list);
    Expression finalExpr = parseExpression(list.getLast());
    return new ProgramNode(classes, declarations,statements, finalExpr);
  }

  private static List<Class> getClasses(int startIndex, ExprList list){
   List<Class> classes = new ArrayList<>();
   for(int i = startIndex; i < list.size() - 1; i++){
     if (!(list.get(i) instanceof ExprList innerList)) {
       ErrorNode err = new ErrorNode("Classes must be a list", list.get(i));
       errors.add(err);
       classes.add(err);
       break;
     }
     if(!isAtom(innerList.getFirst(), "class")){
       break;
     }
     classes.add(parseClass(innerList));
   }

   return classes;
  }
  private static List<Declaration> getDeclarations(int startIndex, ExprList list) {
    List<Declaration> declarations = new ArrayList<>();
    for (int i = startIndex; i < list.size() - 1; i++) {
      if (!(list.get(i) instanceof ExprList innerList)) {
        ErrorNode err = new ErrorNode("Declaration must be a list", list.get(i));
        errors.add(err);
        declarations.add(err);
        break;
      }

      if(!isAtom(innerList.getFirst(), "def")){
        break;
      }
      declarations.add(parseDeclaration(list.get(i)));
    }
    return declarations;
  }

/**
 *
 * endIndex := list.size() --> Statements || list.size() -1 --> program
 *  Note to self:
 *  case:
 *    dec, dec dec, stmt1, dec, dec stmt2 --> BAD :(
 *    dec dec dec dec stmt1 stmt1 --> good
 *    will throw an error when we run parseStatement(Dec)
 *    this is called once getdeclerations finds a stmt, so in the case of
 *    ex: dec dec dec stmt1 dec stmt2
 *    it will result in an error node HERE (not getdeclerations) sine we act as if
 *    stmt1 is the starting point for our stmts, not stmt2
 **/
  private static List<Statement> getStatements(int startIndex, int endIndex, ExprList list) {
    List<Statement> statements = new ArrayList<>();
    for (int i = startIndex; i < endIndex; i++) {
      statements.add(parseStatement(list.get(i)));
    }
    return statements;
  }

  // Class ::= (class ClassName (FieldName*) Method*)
  private static Class parseClass(Expr expr){
    if (!(expr instanceof ExprList innerList)) {
      ErrorNode err = new ErrorNode("Classes must be list", expr);
      errors.add(err);
      return err;
    }
    if (innerList.size() < 3) {
      ErrorNode err = new ErrorNode("Class missing required parts ", expr);
      errors.add(err);
      return err;
    }
    if (!isAtom(innerList.get(0), "class")) {
      ErrorNode err = new ErrorNode("Invalid declaration", expr);
      errors.add(err);
      return err;
    }

    Variable className = parseVariable(innerList.get(1));
    List<Variable> fieldNames = parseVariableList(innerList.get(2));
    List<iMethod> methods = parseMethods(innerList.subList(3, innerList.size()));

    return new ClassNode(className, fieldNames, methods);
  }

  private static List<iMethod> parseMethods(List<Expr> list){
    List<iMethod> methods = new ArrayList<>();
    for(Expr expr: list){
      methods.add(parseMethod(expr));
    }
    return methods;
  }

  // Method      ::= (method MethodName (Parameter^*)
  //                    Declaration^*
  //                    Statement^*
  //                    Expression)
  private static iMethod parseMethod(Expr expr){
    if (!(expr instanceof ExprList innerList)) {
      ErrorNode err = new ErrorNode("methods must be list", expr);
      errors.add(err);
      return err;
    }
    if (innerList.size() < 4) {
      ErrorNode err = new ErrorNode("Method is missing a crucial property", expr);
      errors.add(err);
      return err;
    }
    if (!isAtom(innerList.get(0), "method")){
      ErrorNode err = new ErrorNode("Invalid method declaration", expr);
      errors.add(err);
      return err;
    }

    Variable methodName = parseVariable(innerList.get(1));
    List<Variable> parameters = parseVariableList(innerList.get(2));
    List<Declaration> declarations = getDeclarations(3, innerList);
    List<Statement> statements = getStatements(3 + declarations.size(),
            innerList.size() - 1, innerList);
    Expression finalExpression = parseExpression(innerList.getLast());
    return new MethodNode(methodName, parameters, declarations, statements, finalExpression);
  }

  // Declaration ::= (def Variable Expression)
  private static Declaration parseDeclaration(Expr expr) {
    if (!(expr instanceof ExprList innerList)) {
      ErrorNode err = new ErrorNode("Declaration must be list", expr);
      errors.add(err);
      return err;
    }
    if (innerList.size() != 3) {
      ErrorNode err = new ErrorNode("Declaration must include an assignment ", expr);
      errors.add(err);
      return err;
    }

    if (!isAtom(innerList.get(0), "def")){
      ErrorNode err = new ErrorNode("Invalid declaration", expr);
      errors.add(err);
      return err;
    }


    Variable v = parseVariable(innerList.get(1));
    Expression e = parseExpression(innerList.get(2));
    return new DeclarationNode(v,e);
  }

  private static Statement parseStatement(Expr expr) {
    return switch (expr) {
      case ExprList list when list.size() == 3 && isAtom(list.get(0), "while0") ->
              new While0(parseExpression(list.get(1)), parseBlock(list.get(2)));

      case ExprList list when list.size() == 4 && isAtom(list.get(0), "if0") ->
              new If0(parseExpression(list.get(1)),
                      parseBlock(list.get(2)),
                      parseBlock(list.get(3)));
      
      case ExprList list when list.size() == 3 && isAtom(list.get(1), "=") ->
        new AssignmentNode(parseVariable(list.get(0)), parseExpression(list.get(2)));
      case ExprList list when list.size() == 5
              && isAtom(list.get(1), "-->")
              && isAtom(list.get(3), "=") ->
        new FieldAssignment(parseVariable(list.get(0)),
                parseVariable(list.get(2)),
                parseExpression(list.get(4)));
      default -> {
        ErrorNode err = new ErrorNode("Invalid statement", expr);
        errors.add(err);
        yield err;
      }
    };
  }



  // Block      ::= Statement
  //              | (block Decleration^* Statement^+)
  private static Block parseBlock(Expr expr) {
    if (!(expr instanceof ExprList)) {
      ErrorNode err = new ErrorNode("Invalid block", expr);
      errors.add(err);
      return err;
    }

    ExprList list = (ExprList) expr;

    // Case 1: (block Declerations^* Statement+)
    if (list.size() >= 2 && list.getFirst() instanceof Atom && "block".equals(list.getFirst().toString())) {
      List<Declaration> declarations = getDeclarations(1, list);
      List<Statement> stmts = getStatements(declarations.size() + 1, list.size(),list);
      return new BlockNode(declarations,stmts);
    }

    // Case 2: A single statement
    Statement single = parseStatement(expr);
    if (!(single instanceof ErrorNode)) {
      return new BlockNode(new ArrayList<>(), new ArrayList<>(List.of(single)));
    }

    // Case 3: Invalid block
    ErrorNode err = new ErrorNode("Invalid block", expr);
    errors.add(err);
    return err;
  }


  // Expression ::=| GoodNumber -- done
  //               | Variable -- done
  //               | (Variable + Variable)-- done
  //               | (Variable / Variable)-- done
  //               | (Variable == Variable)-- done
  //               | (new ClassName (Variable^*)) -- done
  //                | (Variable --> FieldName) -- done
  //                | (Variable --> MethodName (Variable^*)) -- done
  //                | (Variable isa ClassName) -- done
  private static Expression parseExpression(Expr expr) {
     // Expression ::=| GoodNumber
    if (isGoodNumber(expr)) {
      return new GoodNumber(Double.parseDouble(expr.toString()));
    }

    // Variable
    if (isVariable(expr)) {
      return new VariableNode(expr.toString());
    }

    if (expr instanceof ExprList list) {
      if (list.size() == 3){
        if (isAtom(list.get(0), "new")) {
          // (new ClassName (Variable^*))
          Variable className = parseVariable(list.get(1));
          List<Variable> variableList = parseVariableList(list.get(2));
          return new ClassConstructor(className, variableList);
        }

        if (list.get(1) instanceof Atom) {
          String op = list.get(1).toString();
          if (isOperation(op)) {
            Variable left = parseVariable(list.get(0));
            Variable right = parseVariable(list.get(2));
            // (Variable + Variable) (Variable == Variable) (Variable / Variable)
            switch (op) {
              case "+":
                return new AddOp(left, right);
              case "/":
                return new DivideOp(left, right);
              case "==":
                return new CompareOp(left, right);
              case "isa":
                return new IsA(left, right);
              case "-->":
                return new FieldReference(left, right);
              default:
                ErrorNode err = new ErrorNode("Invalid operator", expr);
                errors.add(err);
                return err;
            }
          }
        }
      } else if(list.size() == 4){
        // (Variable --> MethodName (Variable^*))
        Variable var = parseVariable(list.get(0));
        Variable methodName = parseVariable(list.get(2));
        List<Variable> variables = parseVariableList(list.get(3));
        return new MethodCall(var, methodName, variables);
      }
    }

    ErrorNode err = new ErrorNode("Invalid expression", expr);
    errors.add(err);
    return err;
  }

  private static List<Variable> parseVariableList(Expr list){
    if(!(list instanceof ExprList varList)){
      ErrorNode err = new ErrorNode("List of variables must be a list", list);
      errors.add(err);
      return new ArrayList<Variable>(List.of(err));
    }

    List<Variable> variables = new ArrayList<>();
    for(Expr expr: varList){
      variables.add(parseVariable(expr));
    }
    return variables;
  }

  private static boolean isOperation(String op) {
    HashSet<String> keywords = new HashSet<>(Arrays.asList("+", "/", "==", "-->", "isa"));
    return keywords.contains(op);
  }


  private static boolean isGoodNumber(Expr expr) {
    if (!(expr instanceof Atom)) {
      return false;
    }

    String s = expr.toString();

    try {
      double num = Double.parseDouble(s);
      boolean withinRange = num >= -1000.0 && num <= 1000.0;
      if (!s.contains(".")) {
        return false;
      }
      return withinRange && s.split("\\.", 2)[1].length() <= 1;
    } catch (NumberFormatException e) {
      return false;
    }
  }



  private static Variable parseVariable(Expr expr) {
    if (isVariable(expr)) {
      return new VariableNode(expr.toString());
    }

    ErrorNode err = new ErrorNode("Invalid variable", expr);
    errors.add(err);
    return err;
  }

  //  The set of Variables consists of all symbols, minus keywords
  private static boolean isVariable(Expr expr) {
    if (expr instanceof Atom) {
      String s = expr.toString();
      return isName(s) && isNotKeyword(s);
    }
    return false;
  }

  private static boolean isNotKeyword(String s) {
    HashSet<String> keywords = new HashSet<>(Arrays.asList("def","block", "while0", "if0", "+", "=",
            "/", "==", "class", "method", "isa", "-->", "new"));
    return !keywords.contains(s);
  }


  private static boolean isAtom(Expr expr, String s) {
    return expr instanceof Atom && expr.toString().equals(s);
  }

  //  The set of Variables consists of all symbols, minus keywords

  /**
   * Regex matching for a name.
   * A name is a alphabetical (upper/lowercase possible) string which can be at
   * most 20 characters long.
   *
   * @param s the input from an expression.
   * @return true if the input is a name.
   */
  public static boolean isName(String s) {
    return s != null && s.matches("^[A-Za-z]{1,20}$");
  }

}
