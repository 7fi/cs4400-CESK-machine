import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jfkbits.Atom;
import jfkbits.ExprList;
import jfkbits.LispParser;
import jfkbits.LispParser.Expr;
import jfkbits.LispTokenizer;

public class xparse {
  static List<ErrorNode> errors = new ArrayList<>();

  public static TypedSystemNode parse() {

    Expr example = null; // badd

    try {
      String str = parseInput();
      LispParser parser = constructParser(str);
      example = parser.parseExpr();
    } catch (LispParser.ParseException | IOException e) {
      System.out.print("\"parser error\"");
      System.exit(1);
    }

    TypedSystemNode AST = (TypedSystemNode) parseSystem(example);

    if (!errors.isEmpty()) {
      System.out.print("\"parser error\"");

//     for(ErrorNode error : errors) System.err.println(error);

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

  // old
  // TypedSystem ::= (TypedModule^*
  //                   Import^*
  //                   Declaration^*
  //                   Statement^*
  //                   Expression)

  // now:
  //  MixedSystem ::= (MixedModule^*
  //  MixedImport^*
  //  Declaration^*
  //  Statement^*
  //  Expression)

  private static iSystem parseSystem(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("System must be list", expr);
    }
    if (list.isEmpty()) {
      return createError("Empty mixed system", expr);
    }
    List<iModule> modules = getAndParseItems(0, list.size() -1, list, new HashSet<String>(List.of("tmodule", "module")));
    List<iImport> imports = getAndParseItems(modules.size(),list.size() -1, list, new HashSet<String>(List.of("timport", "import")));
    List<iDeclaration> declarations = getAndParseItems(modules.size() + imports.size(),
            list.size() - 1, list, new HashSet<String>(List.of("def")));

    // special
    List<iStatement> statements = getAndParseItems(modules.size() + imports.size() + declarations.size(),
            list.size() -1, list, new HashSet<String>(List.of("statement")));
    iExpression finalExpr = parseExpression(list.getLast());

    return new TypedSystemNode(modules, imports, declarations, statements, finalExpr);
  }


  // old                 0        1         2->n     n+1
  //   Module      ::= (module ModuleName Import^* Class)
  // new                0       1           2->n    n+1   n+2
  // TypedModule ::= (tmodule ModuleName Import^* Class Shape)
  private static iModule parseModule(Expr expr) {
    if (!(expr instanceof ExprList list)) {
      return createError("Modules must be list", expr);
    }
    if (list.size() < 3) {
      return createError("Module missing required parts ", expr);
    }
    if (!doesAtomMatchString(list.get(0), "tmodule") && !doesAtomMatchString(list.get(0), "module")) {
      return createError("Invalid module", expr);
    }
    boolean typed = list.getFirst().toString().equals("tmodule");

    iVariable moduleName = parseVariable(list.get(1));
    int offset = typed ? 2 : 1;

    List<iImport> imports = getAndParseItems(2,list.size() - offset, list, new HashSet<String>(List.of("timport", "import")));
    for (iImport importEd : imports) {
      if (!typed && importEd instanceof TypedImportNode) {
        return createError("Import missing required parts ", expr);
      }
    }
    int numberOfClasses = list.size() - (offset + 1) - imports.size();
    if(numberOfClasses != 1) {
      return createError("Too many/few classes " + numberOfClasses, expr);

    }

    if(typed) {
      iShape moduleShape = parseShape(list.getLast());
      iClass classObj = parseClass(list.get(list.size() - offset), moduleShape);
      return new TypedModuleNode(moduleName, imports, classObj, moduleShape);
    }else{
      iClass classObj = parseClass(list.get(list.size() - offset), null);
      return new ModuleNode(moduleName, imports, classObj);
    }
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

    List<iFieldType> fieldTypes = getAndParseItems(0, listOfFieldTypes.size(), listOfFieldTypes, new HashSet<String>(List.of("fieldtype")));
    List<iMethodType> methodTypes = getAndParseItems(0, listOfMethodTypes.size(), listOfMethodTypes, new HashSet<String>(List.of("methodtype")));

    return new ShapeNode(fieldTypes, methodTypes);
  }

// Import      ::= (import ModuleName)
  private static iImport parseImport(Expr expr) {
    if (!(expr instanceof ExprList innerList)) {
      return createError("Import must be list", expr);
    }
    if (innerList.size() < 2 || innerList.size() > 3) {
      return createError("Import missing required parts ", expr);
    }
    if (!doesAtomMatchString(innerList.get(0), "import")
            && !doesAtomMatchString(innerList.get(0), "timport")) {
      return createError("Invalid import", expr);
    }
    boolean typed = innerList.getFirst().toString().equals("timport");
    if(typed && innerList.size() != 3){
      return createError("Invalid typed import size", expr);
    }

    if(!typed && innerList.size() != 2){
      return createError("Invalid untyped import size", expr);
    }

    iVariable moduleName = parseVariable(innerList.get(1));

    if(typed) {
      iShape importShape = parseShape(innerList.get(2));
      return new TypedImportNode(moduleName, importShape);
    } else{
      return new ImportNode(moduleName);
    }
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
    if (expr instanceof ExprList exprlist) {
      return parseShape(exprlist);
    }

    if(doesAtomMatchString(expr, "Number")) {
      return new NumberTypeNode();
    } else {
      return createError("Invalid type", expr);
    }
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
    List<iType> paramTypes = new ArrayList<>();
    for(Expr paramType : paramTypeList){
      paramTypes.add(parseType(paramType));
    }

    iType type = parseType(list.getLast());

    return new MethodTypeNode(methodName, paramTypes, type);
  }

  // set(mod, tmod)

  // mod tmod  tmod mod

  private static <T extends iASTNode> List<T> getAndParseItems(
          int startIndex,
          int endExclusive,
          ExprList list,
          Set<String> keywords
  ) {
    List<T> listItems = new ArrayList<>();

    boolean headless = isHeadLess(keywords);

    for (int i = startIndex; i < endExclusive; i++) {
      Expr e = list.get(i);

      if (!(e instanceof ExprList inner) || inner.isEmpty()) {
        ErrorNode err = createError("Item must be list", e);
        listItems.add((T) err);
        continue;
      }

      String head;
      if (headless) {
        //  "statement" "fieldtype" "methodtype"
        head = keywords.iterator().next();
      } else {
        Expr headExpr = inner.getFirst();
        head = (headExpr instanceof Atom) ? headExpr.toString() : null;

        if (head == null || !keywords.contains(head)) {
          break;
        }

      }

      iASTNode parsed = parseByKeyword(head, inner);
      listItems.add((T) parsed);
    }

    return listItems;
  }

  private static boolean isHeadLess(Set<String> keywords) {
   return keywords.size() == 1 &&
            (keywords.contains("statement") ||
                    keywords.contains("fieldtype") ||
                    keywords.contains("methodtype"));
  }
  private static iASTNode parseByKeyword(String keyword, ExprList inner) {
    return switch (keyword) {
      case "import", "timport" -> parseImport(inner);
      case "module", "tmodule" -> parseModule(inner);
      case "def" -> parseDeclaration(inner);
      case "statement" -> parseStatement(inner);
      case "fieldtype" -> parseFieldType(inner);
      case "methodtype" -> parseMethodType(inner);
      default -> createError("Unknown keyword: " + keyword, inner);
    };
  }

  // Class ::= (class ClassName (FieldName*) Method*)
  private static iClass parseClass(Expr expr, iShape shape){
    if (!(expr instanceof ExprList innerList)) {
      return createError("Classes must be list", expr);
    }
    if (innerList.size() < 3) {
      return createError("Class missing required parts ", expr);
    }
    if (!doesAtomMatchString(innerList.get(0), "class")) {
      return createError("Invalid declaration", expr);
    }

    iVariable className = parseVariable(innerList.get(1));
    List<iVariable> fieldNames = parseVariableList(innerList.get(2));
    List<iMethod> methods = parseMethods(innerList.subList(3, innerList.size()));

    return new ClassNode(className, fieldNames, methods, shape);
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
    if (!doesAtomMatchString(innerList.get(0), "method")){
      return createError("Invalid method declaration", expr);
    }

    iVariable methodName = parseVariable(innerList.get(1));
    List<iVariable> parameters = parseVariableList(innerList.get(2));
    List<iDeclaration> declarations = getAndParseItems(3, innerList.size() -1,innerList, new HashSet<String>(List.of("def")));
    List<iStatement> statements = getAndParseItems(3 + declarations.size(),
            innerList.size() - 1, innerList,  new HashSet<String>(List.of("statement")));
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

    if (!doesAtomMatchString(innerList.get(0), "def")){
      return createError("Invalid declaration", expr);
    }

    iVariable v = parseVariable(innerList.get(1));
    iExpression e = parseExpression(innerList.get(2));
    return new DeclarationNode(v,e);
  }

  private static iStatement parseStatement(Expr expr) {
    return switch (expr) {
      case ExprList list when list.size() == 3 && doesAtomMatchString(list.get(0), "while0") ->
              new While0(parseExpression(list.get(1)), parseBlock(list.get(2)));

      case ExprList list when list.size() == 4 && doesAtomMatchString(list.get(0), "if0") ->
              new If0(parseExpression(list.get(1)),
                      parseBlock(list.get(2)),
                      parseBlock(list.get(3)));

      case ExprList list when list.size() == 3 && doesAtomMatchString(list.get(1), "=") ->
              new AssignmentNode(parseVariable(list.get(0)), parseExpression(list.get(2)));
      case ExprList list when list.size() == 5
              && doesAtomMatchString(list.get(1), "-->")
              && doesAtomMatchString(list.get(3), "=") ->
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
      List<iDeclaration> declarations = getAndParseItems(1, list.size() -1, list, new HashSet<String>(List.of("def")));
      List<iStatement> stmts = getAndParseItems(declarations.size() + 1, list.size(),list, new HashSet<String>(List.of("statement")));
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
        if (doesAtomMatchString(list.get(0), "new")) {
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
            "/", "==", "class", "method", "isa", "-->", "new", "tmodule", "module", "Body", "timport", "import"));
    return !keywords.contains(s);
  }


  private static boolean doesAtomMatchString(Expr expr, String s) {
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
