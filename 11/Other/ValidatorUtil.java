import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ValidatorUtil {
  public static <T extends iASTNode> void validateChildren(List<T> children, Environment env, ValidationResult vr) {
    if (!children.isEmpty() && children.get(0) instanceof iDeclaration) {
      for (iASTNode node : children) {
        iDeclaration dec = (iDeclaration) node;
        dec.validate(env, vr);
        env.variables.put(((DeclarationNode) dec).variable, new Location());
      }
    } else {
      for(T node: children){
        node.validate(env, vr);
      }
    }

  }

  public static <T extends iASTNode> void linkChildren(List<T> children, Map<iVariable, iVariable> old2New, iVariable prefix) {
      for(T node: children){
        node.link(old2New, prefix);
      }
  }

  public static boolean notAllUnique(List<iVariable> given) {
    return new HashSet<>(given).size() != given.size();
  }

  public static void notAllUnique(List<iVariable> given, ValidationResult vr) {
    if(new HashSet<>(given).size() != given.size()) {
      vr.add(new ASTErrorNode(new VariableNode(""),"\"duplicate method, field, or parameter name\""));
    }
  }

  public static void hasUndeclaredVariableError(iVariable className,
                                               Environment env,
                                               ValidationResult vr) {
    if (!env.containsClass(className)) {
      vr.add(new ASTErrorNode(className, "\"undeclared variable error\""));
    }
  }

  public static void validateBadImports(iASTNode currNode, Environment env, ValidationResult vr, List<iImport> imports) {
    Environment newEnv = new Environment(env);
    Map<iVariable, iShape> moduleShapeMap = new HashMap<iVariable, iShape>();

    for (iImport i : imports) {
      iModule modNode = newEnv.modules.get(i.getModuleName());
      if (modNode == null) {
        continue;
      }
      ClassNode classNodeFromMod = modNode.getClassNode();
      newEnv.classes.put(classNodeFromMod.className, classNodeFromMod);
      // TODO: make seperate methods to read as four lines

      //A tmodule must import modules via a timport specification.
      //if untyped import, must refer to be typedmodule
      if (!i.isTyped() && !newEnv.modules.get(i.getModuleName()).isTyped()) {
        vr.add(new ASTErrorNode(currNode, "\"bad import\""));
        continue;
      }

      // A tmodule may not import the same module using two different Shapes.
      if (i.isTyped() && (i instanceof TypedImportNode typedImportNode)
              && moduleShapeMap.containsKey(typedImportNode.moduleName)
              && !moduleShapeMap.get(typedImportNode.moduleName).equals(typedImportNode.shape)) {
        vr.add(new ASTErrorNode(currNode, "\"bad import\""));
        continue;
      }

      // A tmodule may not import a tmodule using a timport specification.
      if (i.isTyped() && (i instanceof TypedImportNode typedImportNode)
              && newEnv.modules.get(typedImportNode.moduleName) instanceof TypedModuleNode) {
        vr.add(new ASTErrorNode(currNode, "\"bad import\""));
        continue;
      }

      if (i.isTyped() && (i instanceof TypedImportNode typedImportNode)) {
        moduleShapeMap.put(typedImportNode.moduleName, typedImportNode.shape);
      } else if (!i.isTyped() && i instanceof ImportNode importNode
              && newEnv.modules.get(importNode.moduleName) instanceof TypedModuleNode typedMod) { // must be untyped import that is importing typed module
        iShape moduleType = typedMod.shape;
        moduleShapeMap.put(importNode.moduleName, moduleType);
      }

    }
  }

  public static void synthesizeBody(Map<iVariable, iVariable> module2Class,
                                             List<iModule> oldModules,
                                             List<iModule> newModules,
                                             List<iImport> oldImports,
                                             List<iImport> newImports,
                                             iVariable intoName) {
    for (iImport imp: oldImports) {
      iImport potentiallySynthesizedImport = synthesizeImport(imp, module2Class, intoName, oldModules, newModules);
      newImports.add(potentiallySynthesizedImport);
    }
  }

  /**
   * Takes in a list of "newModules" and adds the synthesized module to it.
   */
  public static iImport synthesizeImport(iImport imp, Map<iVariable, iVariable> module2Class,
                                         iVariable intoName,
                                         List<iModule> oldModules,
                                         List<iModule> newModules) {
    if (imp instanceof TypedImportNode timp) {
      iModule oldModule = getModule(oldModules, timp.getModuleName());

      iVariable renamedModName = new VariableNode(oldModule.getModuleName() + ".into." + intoName);
      TypedModuleNode newMod = oldModule.assignShape(renamedModName, timp.shape);
      newModules.add(newMod);

      module2Class.put(newMod.getModuleName(), newMod.getClassName());

      return new ImportNode(renamedModName);
    }
    iModule oldModule = getModule(oldModules, imp.getModuleName());
    newModules.add(oldModule);
    return imp;
  }


  private static iModule getModule(List<iModule> modules, iVariable moduleName){
    // I really hate this whole searching bs
    iModule foundModule = null;
    for(iModule module: modules){
      if(module.getModuleName().equals(moduleName)){
        foundModule = module;
      }
    }
    if (foundModule == null){
      // this logically is not needed, but only cause java requires it
      System.err.println("this broke even tho its valid, added this if statement to satisfy java's " +
              "null check requirements");

      // TODO Shouldn't we be throwing an exception here!? and then whats the point of this check if we could just let java throw a null pointer...
      return null;
    }
    return foundModule;
  }
}
