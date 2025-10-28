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

  public static iSystem parse() {

    Expr example = null; // badd

    try {
      String str = parseInput();
      LispParser parser = constructParser(str);
      example = parser.parseExpr();
    } catch (LispParser.ParseException | IOException e) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }

    iSystem AST = parseSystem(example);

    if (!errors.isEmpty()) {
      System.out.print("\"parser error\"");

     // for(ErrorNode error : errors) System.out.println(error);

      System.exit(1);
    }

    return AST;
  }

  private static String parseInput() throws IOException {
    return new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
  }

  private static LispParser constructParser(String str) {
    LispTokenizer tzr = new LispTokenizer(str);
    return new LispParser(tzr);
  }

  private static iSystem parseSystem(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Program must be list", expr);
    }
    if (list.isEmpty()) {
      return createError("Empty program", expr);
    }
    List<Expr> unparsedModules = getItems(0, list, "module");
    List<iModule> modules = parseModules(unparsedModules);
    List<Expr> unparsedimports = getItems(modules.size(), list, "import");
    List<iImport> inputs = parseImports(unparsedimports);
    List<Expr> unparseddeclarations = getItems(modules.size() + inputs.size(), list, "def");
    List<iDeclaration> declarations = parseDeclerations(unparseddeclarations);
    List<iStatement> statements = getStatements(modules.size() + inputs.size() + declarations.size(), list.size() -1,
            list);
    iExpression finalExpr = parseExpression(list.getLast());

    return new SystemNode(modules, inputs, declarations, statements, finalExpr);
  }


  // Program ::= (Class^* Declaration^* Statement^* Expression)
  private static iProgram parseProgram(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Program must be list", expr);
    }
    if (list.isEmpty()) {
      return createError("Empty program", expr);
    }

    List<Expr> unparsedClasses = getItems(0, list, "class");
    List<iClass> classes = parseClasses(unparsedClasses);
    List<Expr> unparseddeclarations = getItems(classes.size(), list, "def");
    List<iDeclaration> declarations = parseDeclerations(unparseddeclarations);
    List<iStatement> statements = getStatements(classes.size()+ declarations.size(), list.size() -1,
            list);
    iExpression finalExpr = parseExpression(list.getLast());
    return new ProgramNode(classes, declarations,statements, finalExpr);
  }

  private static List<iClass> parseClasses(List<Expr> list) {
    List<iClass> classes = new ArrayList<>();
    for (Expr expr : list) {
      classes.add(parseClass(expr));
    }
    return classes;
  }

  private static List<iDeclaration> parseDeclerations(List<Expr> list) {
    List<iDeclaration> declarations = new ArrayList<>();
    for (Expr expr : list) {
      declarations.add(parseDeclaration(expr));
    }
    return declarations;
  }

  private static List<iModule> parseModules(List<Expr> list) {
    List<iModule> modules = new ArrayList<>();
    for (Expr expr : list) {
      modules.add(parseModule(expr));
    }
    return modules;
  }
  private static List<iImport> parseImports(List<Expr> list) {
    List<iImport> imports = new ArrayList<>();
    for (Expr expr : list) {
      imports.add(parseImport(expr));
    }
    return imports;
  }

  private static iModule parseModule(Expr expr) {
    if (!(expr instanceof ExprList innerList)) {
      return createError("Modules must be list", expr);
    }
    if (innerList.size() < 3) {
      return createError("Module missing required parts ", expr);
    }
    if (!isAtom(innerList.get(0), "module")) {
      return createError("Invalid module", expr);
    }

    iVariable moduleName = parseVariable(innerList.get(1));
    List<Expr> unparsedImports = getItems(2, innerList, "import");
    List<iImport> imports = parseImports(unparsedImports);
    iClass classObj = parseClass(innerList.getLast());

    return new ModuleNode(moduleName,imports,classObj);
  }


  private static iImport parseImport(Expr expr) {
    if (!(expr instanceof ExprList innerList)) {
      return createError("Import must be list", expr);
    }
    if (innerList.size() != 2) {
      return createError("Import missing required parts ", expr);
    }
    if (!isAtom(innerList.get(0), "import")) {
      return createError("Invalid import", expr);
    }
    iVariable moduleName = parseVariable(innerList.get(1));

    return new ImportNode(moduleName);
  }

  private static List<Expr> getItems(int startIndex, ExprList list, String keyword){
    List<Expr> listItems = new ArrayList<>();
    for(int i = startIndex; i < list.size() - 1; i++){
      if (!(list.get(i) instanceof ExprList)) {
        ErrorNode err = createError("Item must be list", list.get(i));
//        listItems.add(err);
      }
      ExprList innerList = (ExprList) list.get(i);
      if(!isAtom(innerList.getFirst(), keyword)){
        break;
      }
      listItems.add(innerList);
    }

    return listItems;
  }

//
//  private static List<iDeclaration> getDeclarations(int startIndex, ExprList list) {
//    List<iDeclaration> declarations = new ArrayList<>();
//    for (int i = startIndex; i < list.size() - 1; i++) {
//      if (!(list.get(i) instanceof ExprList )) {
//        ErrorNode err = createError("Declaration must be list", list.get(i));
//        declarations.add(err);
//      }
//      ExprList innerList = (ExprList) list.get(i);
//      if(!isAtom(innerList.getFirst(), "def")){
//        break;
//      }
//      declarations.add(parseDeclaration(list.get(i)));
//    }
//    return declarations;
//  }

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
  private static List<iStatement> getStatements(int startIndex, int endIndex, ExprList list) {
    List<iStatement> statements = new ArrayList<>();
    for (int i = startIndex; i < endIndex; i++) {
      statements.add(parseStatement(list.get(i)));
    }
    return statements;
  }

  // Class ::= (class ClassName (FieldName*) Method*)
  private static iClass parseClass(Expr expr){
    if (!(expr instanceof ExprList innerList)) {
      return createError("Classes must be list", expr);
    }
    if (innerList.size() < 3) {
      return createError("Class missing required parts ", expr);
    }
    if (!isAtom(innerList.get(0), "class")) {
      return createError("Invalid declaration", expr);
    }

    iVariable className = parseVariable(innerList.get(1));
    List<iVariable> fieldNames = parseVariableList(innerList.get(2));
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
      return createError("methods must be list", expr);
    }
    if (innerList.size() < 4) {
      return createError("Method is missing a crucial property", expr);
    }
    if (!isAtom(innerList.get(0), "method")){
      return createError("Invalid method declaration", expr);
    }

    iVariable methodName = parseVariable(innerList.get(1));
    List<iVariable> parameters = parseVariableList(innerList.get(2));
    List<Expr> unparseddeclarations = getItems(3, innerList, "def");
    List<iDeclaration> declarations = parseDeclerations(unparseddeclarations);
    List<iStatement> statements = getStatements(3 + declarations.size(),
            innerList.size() - 1, innerList);
    iExpression finalExpression = parseExpression(innerList.getLast());
    return new MethodNode(methodName, parameters, declarations, statements, finalExpression);
  }

  // Declaration ::= (def Variable Expression)
  private static iDeclaration parseDeclaration(Expr expr) {
    if (!(expr instanceof ExprList innerList)) {
      return createError("Declaration must be list", expr);
    }
    if (innerList.size() != 3) {
      return createError("Declaration must include an assignment ", expr);
    }

    if (!isAtom(innerList.get(0), "def")){
      return createError("Invalid declaration", expr);
    }

    iVariable v = parseVariable(innerList.get(1));
    iExpression e = parseExpression(innerList.get(2));
    return new DeclarationNode(v,e);
  }

  private static iStatement parseStatement(Expr expr) {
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
        yield createError("Invalid statement", expr);
      }
    };
  }



  // Block      ::= Statement
  //              | (block Decleration^* Statement^+)
  private static iBlock parseBlock(Expr expr) {
    if (!(expr instanceof ExprList)) {
      return createError("Invalid block", expr);
    }

    ExprList list = (ExprList) expr;

    // Case 1: (block Declerations^* Statement+)
    if (list.size() >= 2 && list.getFirst() instanceof Atom && "block".equals(list.getFirst().toString())) {
      List<Expr> unparseddeclarations = getItems(1, list, "def");
      List<iDeclaration> declarations = parseDeclerations(unparseddeclarations);
      List<iStatement> stmts = getStatements(declarations.size() + 1, list.size(),list);
      return new BlockNode(declarations,stmts);
    }

    // Case 2: A single statement
    iStatement single = parseStatement(expr);
    if (!(single instanceof ErrorNode)) {
      return new BlockNode(new ArrayList<>(), new ArrayList<>(List.of(single)));
    }

    // Case 3: Invalid block
    return createError("Invalid block", expr);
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
  private static iExpression parseExpression(Expr expr) {
    if (isGoodNumber(expr)) {
      return new GoodNumber(Double.parseDouble(expr.toString()));
    }

    if (isVariable(expr)) {
      return new VariableNode(expr.toString());
    }

    if (expr instanceof ExprList list) {
      if (list.size() == 3){
        if (isAtom(list.get(0), "new")) {
          // (new ClassName (Variable^*))
          iVariable className = parseVariable(list.get(1));
          List<iVariable> variableList = parseVariableList(list.get(2));
          return new ObjectConstructor(className, variableList);
        }

        if (list.get(1) instanceof Atom) {
          String op = list.get(1).toString();
          if (isOperation(op)) {
            iVariable left = parseVariable(list.get(0));
            iVariable right = parseVariable(list.get(2));
            return switch (op) {
              case "+"   -> new AddOp(left, right);
              case "/"   -> new DivideOp(left, right);
              case "=="  -> new CompareOp(left, right);
              case "isa" -> new IsA(left, right);
              case "-->" -> new FieldReference(left, right);
              default    -> createError("Invalid operator", expr);
            };
          }
        }
      } else if(list.size() == 4){
        // (Variable --> MethodName (Variable^*))
        iVariable var = parseVariable(list.get(0));
        iVariable methodName = parseVariable(list.get(2));
        List<iVariable> variables = parseVariableList(list.get(3));
        return new MethodCall(var, methodName, variables);
      }
    }

    return createError("Invalid expression", expr);
  }

  private static List<iVariable> parseVariableList(Expr list){
    if(!(list instanceof ExprList varList)){
      ErrorNode err = createError("List of variables must be a list", list);;
      return new ArrayList<iVariable>(List.of(err));
    }

    List<iVariable> variables = new ArrayList<>();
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



  private static iVariable parseVariable(Expr expr) {
    if (isVariable(expr)) {
      return new VariableNode(expr.toString());
    }
    return createError("Invalid variable", expr);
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
            "/", "==", "class", "method", "isa", "-->", "new", "module", "import"));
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


  private static ErrorNode createError(String message, Expr expr) {
    ErrorNode err = new ErrorNode(message, expr);
    errors.add(err);
    return err;
  };
}
