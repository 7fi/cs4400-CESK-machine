import java.util.*;

public class ModuleNode implements iModule{

  iVariable moduleName;
  List<iImport> imports;
  iClass classNode;

  public ModuleNode(iVariable moduleName, List<iImport> imports, iClass classNode){
    this.moduleName = moduleName;
    this.imports = imports;
    this.classNode = classNode;
  }

  @Override
  public boolean equals(Object o){
    if(o instanceof ModuleNode m){
      return moduleName.equals(m.moduleName);
    }
    return false;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {
    if(env.modules.containsKey(moduleName)){
      vr.add(new ASTErrorNode(this, "\"duplicate module name\""));
    } else {
      ValidatorUtil.validateChildren(imports, env, vr);
      env.modules.put(moduleName, this);
    }

    Environment classEnv = new Environment();
    for (iImport importName : imports) {
      ModuleNode modNode = (ModuleNode) env.modules.get(((ImportNode)importName).moduleName);
      if(modNode == null){
        vr.add(new ASTErrorNode(this, "\"undeclared variable error\""));
        continue;
      }
      ClassNode classNodeFromMod = (ClassNode)modNode.classNode;
      classEnv.classes.put(classNodeFromMod.className, classNodeFromMod);
    }

    this.classNode.validate(classEnv, vr);
  }

  @Override
  public boolean isTyped() {
    return false;
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> module2Class, iVariable prefix) {
    Map<iVariable, iVariable> oldClassName2NewClassName = new HashMap<>();
    for (iImport imp: imports) {
      iVariable importModuleName = ((ImportNode)imp).moduleName;
      iVariable oldClassName = module2Class.get(importModuleName);
      iVariable newClassName = oldClassName.prefixName(importModuleName);

      oldClassName2NewClassName.put(oldClassName, newClassName);
    }

    classNode.link(oldClassName2NewClassName, this.moduleName);

    for(Map.Entry<iVariable, iVariable> entry: oldClassName2NewClassName.entrySet()){
      iVariable moduleName = new VariableNode(entry.getValue().toString().split("\\$")[0]);
      iVariable oldClassName = entry.getKey();
      module2Class.put(moduleName, oldClassName);
    }
  }

  @Override
  public List<iModule> synthesizeModule(Map<iVariable, iVariable> module2Class, List<iModule> modules){
    List<iImport> newImports = new ArrayList<>();
    List<iModule> newSynthesisedModules = new ArrayList<>();
    for (iImport imp: imports) {
      iVariable importModuleName = ((ImportNode)imp).moduleName;
      if (imp instanceof TypedImportNode timp) {
        // here we are importing either typed or untyped,

        iModule oldModule = null;
        for(iModule module: modules){
          if(module.getModuleName().equals(importModuleName)){
            oldModule = module;
          }
        }

        if (oldModule == null){
          System.err.println("this broke even tho its valid, added this if statement to satisfy java's " +
                  "null check requirements");
          // this logically is not needed, but only cause java requires it
        }

        iVariable renamedModName = new VariableNode(timp.getModuleName().toString() + ".into." + this.moduleName.toString());
        TypedModuleNode newMod = oldModule.assignShape(renamedModName, timp.shape);
        newSynthesisedModules.add(newMod);

        imp = new ImportNode(renamedModName);

        module2Class.put(renamedModName, oldModule.getClassName());
      }
      newImports.add(imp);
    }
    this.imports = newImports;
    return newSynthesisedModules;
  }

  public TypedModuleNode assignShape(iVariable newName,iShape shape){
    this.getClassNode().shape = shape;
    return new TypedModuleNode(newName, this.imports, this.classNode, shape);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(module ");
    sb.append(moduleName).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    sb.append(classNode.toString());
    sb.append(")\n");
    return sb.toString();
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }

  @Override
  public iVariable getModuleName() {
    return this.moduleName;
  }

  @Override
  public iVariable getClassName() {
    return ((ClassNode)this.classNode).className;
  }

  @Override
  public ClassNode getClassNode() {
    return (ClassNode) this.classNode;
  }
}
