import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ClassNode implements iClass{
  public iVariable className;
  List<iVariable> fields;
  List<iMethod> methods;
  iShape shape;

  public ClassNode(iVariable name, List<iVariable> fields, List<iMethod> methods){
    this.className = name;
    this.fields = new ArrayList<>(fields);
    this.methods = new ArrayList<>(methods);
    this.shape = null;
  }

  public ClassNode(iVariable name, List<iVariable> fields, List<iMethod> methods, iShape shape){
    this.className = name;
    this.fields = new ArrayList<>(fields);
    this.methods = new ArrayList<>(methods);
    this.shape = shape;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    ValidatorUtil.notAllUnique(fields, vr);
    ValidatorUtil.notAllUnique(methodNames(), vr);

    // this --> ? should be valid within methods
    env.put(new VariableNode("this"));
    env.classes.put(className, this);
    ValidatorUtil.validateChildren(this.methods, env, vr);
  }

  private List<iVariable> methodNames() {
    List<iVariable> names = new ArrayList<>();
    for (iMethod m : methods) {
      names.add(((MethodNode)m).methodName);
    }
    return names;
  }

  public boolean doesNotContainMethod(iVariable methodName) {
    return this.getMethod(methodName) == null;
  }

  public iMethod getMethod(iVariable methodName) {
    for (iMethod m : methods) {
      if(((MethodNode)m).methodName.equals(methodName)){
        return m;
      }
    }
    return null;
  }

  @Override
  public iASTNode deepCopy() {
    return new ClassNode(new VariableNode(this.className.toString()), this.fields, this.methods, (ShapeNode) this.shape.deepCopy());
  }

  @Override
  public void link(Map<iVariable, iVariable> renamed, iVariable prefix) {
    VariableNode oldName = (VariableNode) this.className.deepCopy();
    this.className.link(renamed, prefix);
    renamed.put(oldName, this.className);

    for(iMethod m : methods){
      m.link(renamed, new VariableNode(""));
    }
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    iShape S = SClasses.get(className);

    // The list of field names match the shape
    if(fields.size() != ((ShapeNode)S).fieldTypes.size()){
      tcr.add(new ASTErrorNode(this, "fields size mismatch"));
      return Optional.empty();
    }

    for (int i = 0; i < fields.size(); i++) {
      if (!fields.get(i).equals(((FieldTypeNode) ((ShapeNode) S).fieldTypes.get(i)).fieldName)) {
        tcr.add(new ASTErrorNode(this, "field name mismatch"));
      }
    }

    Map<iVariable, iType> newTvar = new HashMap<>();
    newTvar.put(new VariableNode("this"), S);

    // The set of method names match the shape
    Set<iVariable> setOfMethodNames = new HashSet<>();
    Set<iVariable> shapeSetOfMethodNames = new HashSet<>();

    for(iMethod m : methods){
      setOfMethodNames.add(((MethodNode)m).methodName);
    }
    for(iMethodType m : ((ShapeNode) S).methodTypes){
      shapeSetOfMethodNames.add(((MethodTypeNode)m).methodName);
    }

    if(!setOfMethodNames.equals(shapeSetOfMethodNames)){
      tcr.add(new ASTErrorNode(this, "method set mismatch"));
    }

    if(methods.size() != ((ShapeNode) S).methodTypes.size()){
      tcr.add(new ASTErrorNode(this, "methods size mismatch"));
      return Optional.empty();
    }

    // All methods are type valid
    for(int i = 0; i < methods.size(); i++){
      // Need to add all method parameters (and types) to tvar
      MethodTypeNode mType = (MethodTypeNode) ((ShapeNode) S).methodTypes.get(i);

      MethodNode mNode = (MethodNode) methods.get(i);
      for (int j = 0; j < methods.size(); j++) {
        if(((MethodNode) methods.get(j)).methodName.equals(mType.methodName)){
          mNode = (MethodNode) methods.get(j);
        }
      }

      if(mType.parameters.size() != mNode.parameters.size()){
        tcr.add(new ASTErrorNode(mNode, "method parameters size mismatch"));
        continue;
      }

      // check that parameters match
      for (int j = 0; j < mType.parameters.size(); j++) {
        iVariable paramName = mNode.parameters.get(j);
        iType methodTypeNode = mType.parameters.get(j);
        newTvar.put(paramName, methodTypeNode);
      }

      // Check return type is correct
      Optional<iType> returnTypeOfMethodI = mNode.typeCheck(SClasses, newTvar, tcr);

      if(returnTypeOfMethodI.isEmpty() || !returnTypeOfMethodI.get().equals(mType.returnType)){
        tcr.add(new ASTErrorNode(mNode, "method return type mismatch"));
      }
    }

    return Optional.of(new NumberTypeNode()); // need to indicate truth
  }


  @Override
  public boolean equals(Object o) {
    if (o instanceof ClassNode) {
      return (this.className.equals(((ClassNode) o).className));
    } else {
      return false;
    }
  }

  @Override
  public int hashCode() {
    return Objects.hash(className);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(class ");
    sb.append(this.className.toString());
    sb.append("(");
    for (iVariable p: this.fields) sb.append(p.toString()).append(" ");
    sb.append(")");
    for (iMethod var : this.methods) sb.append(var.toString()).append(" ");
    sb.append(")\n");
    return sb.toString();
  }
}
