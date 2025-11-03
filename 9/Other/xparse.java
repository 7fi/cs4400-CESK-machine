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

      for(ErrorNode error : errors) System.err.println(error);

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

  // old
  // System      ::= (Module^*
  //                   Import^*
  //                   Declaration^*
  //                   Statement^*
  //                   Expression)

  // new
  // TypedSystem ::= (TypedModule^*
  //                   Import^*
  //                   Declaration^*
  //                   Statement^*
  //                   Expression)

  private static iSystem parseSystem(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Program must be list", expr);
    }
    if (list.isEmpty()) {
      return createError("Empty program", expr);
    }
    List<iModule> modules = getAndParseItems(0, list.size() -1, list, "tmodule");
    List<iImport> imports = getAndParseItems(modules.size(),list.size() -1, list, "import");
    List<iDeclaration> declarations = getAndParseItems(modules.size() + imports.size(),
            list.size() - 1, list, "def");
    // special
    List<iStatement> statements = getAndParseItems(modules.size() + imports.size() + declarations.size(),
            list.size() -1, list, "statement");
    iExpression finalExpr = parseExpression(list.getLast());

    return new SystemNode(modules, imports, declarations, statements, finalExpr);
  }


  // Program ::= (Class^* Declaration^* Statement^* Expression)
  private static iProgram parseProgram(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Program must be list", expr);
    }
    if (list.isEmpty()) {
      return createError("Empty program", expr);
    }

    List<iClass> classes = getAndParseItems(0, list.size() -1, list, "class");
    List<iDeclaration> declarations = getAndParseItems(classes.size(), list.size() -1, list, "def");
    List<iStatement> statements = getAndParseItems(classes.size()+ declarations.size(), list.size() -1,
            list, "statement");
    iExpression finalExpr = parseExpression(list.getLast());
    return new ProgramNode(classes, declarations,statements, finalExpr);
  }


  // old
  //   Module      ::= (module ModuleName Import^* Class)
  // new
  // TypedModule ::= (tmodule ModuleName Import^* Class Shape)
  private static iModule parseModule(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Modules must be list", expr);
    }
    if (list.size() < 3) {
      return createError("Module missing required parts ", expr);
    }
    if (!isAtom(list.get(0), "tmodule")) {
      return createError("Invalid module", expr);
    }

    // tmodule moduleName import import import class shape
    iVariable moduleName = parseVariable(list.get(1));
    List<iImport> imports = getAndParseItems(2,list.size() - 2, list, "import");

    int numberOfClasses = list.size() - 3 - imports.size();
    if(numberOfClasses != 1) {
      return createError("Too many/few classes" + numberOfClasses, expr);
    }

    iClass classObj = parseClass(list.get(list.size() -2));

    iShape moduleShape = parseShape(list.getLast());
    return new TypedModuleNode(moduleName, imports, classObj, moduleShape);
//    return new ModuleNode(moduleName,imports,classObj);
  }

  // Shape      ::= ((FieldType^*) (MethodType^*))
  private static iShape parseShape(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Shape must be list", expr);
    }
    if(list.size() != 2){
      return createError("Ill formed shape", expr);
    }
    if (!(list.getFirst() instanceof ExprList listOfFieldTypes)) {
      return createError("Shape must contain a list of field types (even if empty)", expr);
    }
    if (!(list.getLast() instanceof ExprList listOfMethodTypes)) {
      return createError("Shape must contain a list of method types (even if empty)", expr);
    }

    List<iFieldType> fieldTypes = getAndParseItems(0, listOfFieldTypes.size(), listOfFieldTypes, "fieldtype");
    List<iMethodType> methodTypes = getAndParseItems(0, listOfMethodTypes.size(), listOfMethodTypes, "methodtype");

    return new ShapeNode(fieldTypes, methodTypes);
  }

// Import      ::= (import ModuleName)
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

  private static iFieldType parseFieldType(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Field type must be list", expr);
    }
    if (list.size() != 2) {
      return createError("Field type ill formed", expr);
    }
    iVariable fieldName = parseVariable(list.getFirst());
    iType type = parseType(list.getLast());

    return new FieldTypeNode(fieldName,type);
  }

  private static iType parseType(Expr expr) {
    if (expr instanceof ExprList ) {
      return createError("Type must not be a list", expr);
    }
    if(!isAtom(expr, "Number") && !isAtom(expr, "Shape")){
      return createError("Invalid type", expr);
    }
    String typeName = expr.toString();

    return new TypeNode(typeName);
  }

  private static iMethodType parseMethodType(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Method type must be list", expr);
    }
    if (list.size() != 3) {
      return createError("Method type ill formed", expr);
    }
    if(!(list.get(1) instanceof ExprList paramTypeList)){
      return createError("Method type must contain a list of parameter types", expr);
    }

    iVariable methodName = parseVariable(list.getFirst());
//    List<iType> paramTypes = getAndParseItems(0, list.size(), paramTypeList, "paramtype");
    List<iType> paramTypes = new ArrayList<>();
    for(Expr paramType : paramTypeList){
      paramTypes.add(parseType(paramType));
    }

    iType type = parseType(list.getLast());

    return new MethodTypeNode(methodName, paramTypes, type);
  }

  private static <T extends iASTNode> List<T> getAndParseItems(int startIndex, int endIndex, ExprList list, String keyword) {
    List<T> listItems = new ArrayList<>();

    for (int i = startIndex; i < endIndex; i++) {
      if (!(list.get(i) instanceof ExprList listInner) || listInner.isEmpty()) {
        ErrorNode err = createError("Item must be list", list.get(i));
        listItems.add((T) err);
        continue;
      }

      ExprList innerList = (ExprList) list.get(i);
      if (mustMatchKeywordHead(keyword) && !isAtom(innerList.getFirst(), keyword)) {
        break;
      }
      iASTNode parsed = parseByKeyword(keyword, innerList);
      listItems.add((T) parsed);
    }

    return listItems;
  }

  private static boolean mustMatchKeywordHead(String keyword) {
    return !(keyword.equals("statement")
            || keyword.equals("fieldtype")
            || keyword.equals("methodtype"));
  }

  private static iASTNode parseByKeyword(String keyword, ExprList inner) {
    return switch (keyword) {
      case "import" -> parseImport(inner);
      case "tmodule" -> parseModule(inner);
      case "class" -> parseClass(inner);
      case "def" -> parseDeclaration(inner);
      case "statement" -> parseStatement(inner);
      case "fieldtype" -> parseFieldType(inner);
      case "methodtype" -> parseMethodType(inner);
      default -> createError("Unknown keyword: " + keyword, inner);
    };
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
    List<iDeclaration> declarations = getAndParseItems(3, innerList.size() -1,innerList, "def");
    List<iStatement> statements = getAndParseItems(3 + declarations.size(),
            innerList.size() - 1, innerList, "statement");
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
      List<iDeclaration> declarations = getAndParseItems(1, list.size() -1, list, "def");
      List<iStatement> stmts = getAndParseItems(declarations.size() + 1, list.size(),list, "statement");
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
