import java.util.List;
import java.util.Map;
import java.util.Optional;

import jfkbits.LispParser.Expr;

public class ErrorNode implements iExpression,
        iStatement,
        iVariable,
        iProgram,
        iBlock,
        iDeclaration,
        iClass,
        iMethod,
        iASTNode,
        iSystem,
        iModule,
        iImport,
        iValue,
        iMethodType,
        iFieldType,
        iShape,
        iType {
  String message;
  Expr source;

  ErrorNode(String msg, Expr src) {
    this.message = msg; this.source = src;
  }
  @Override
  public void validate(Environment env, ValidationResult vr) {
  }

  @Override
  public iASTNode deepCopy() {
    return new ErrorNode(this.message, this.source);
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public String toString() {
    return "ErrorNode(" + message + " at " + source + ")";
  }

  @Override
  public void searchTransition(CESKState cesk) {

  }

  @Override
  public CESKState transition(CESKState cesk, iValue value) {
    return null;
  }


  @Override
  public iExpression incrementName() {
    return this;
  }

  @Override
  public boolean isGoodNumber() {
    return false;
  }

  @Override
  public boolean isObject() {
    return false;
  }

  @Override
  public CESKState step(CESKState cesk) {
    return null;
  }

  @Override
  public iValue conforms(iType type, CESKState cesk) {
    System.err.println("Somehow called conforms on an ErrorNode. Check our debugger");
    return null;
  }


  @Override
  public iVariable prefixName(iVariable prefix) {
    return prefix;
  }

  @Override
  public iVariable getModuleName() {
    return null;
  }

  @Override
  public iVariable getClassName() {
    return null;
  }

  @Override
  public ClassNode getClassNode() {
    return null;
  }

  @Override
  public void buildSClassesWithModules(List<iModule> modules, Map<iVariable, iShape> SClasses) {

  }

  @Override
  public boolean isTyped() {
    return false;
  }

  @Override
  public TypedModuleNode assignShape(iVariable newName, iShape shape) {
    return null;
  }

  @Override
  public List<iModule> synthesizeModule(Map<iVariable, iVariable> module2Class, List<iModule> modules) {
    return null;
  }
}