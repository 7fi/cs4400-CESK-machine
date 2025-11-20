import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SystemNode implements iSystem{

  List<iModule> modules;
  List<iImport> imports;
  List<iDeclaration> declarations;
  List<iStatement> statements;
  iExpression finalExpression;

  public SystemNode(List<iModule> modules, List<iImport> imports, List<iDeclaration> declarations,
                    List<iStatement> statements,  iExpression finalExpression) {
    this.modules = modules;
    this.imports = imports;
    this.declarations = declarations;
    this.statements = statements;
    this.finalExpression = finalExpression;
  }

  public SystemNode transformToUntypedSystem(){
    List<iModule> untypedModules = new ArrayList<>();
    for (iModule module : modules){
      if(module instanceof TypedModuleNode){
        untypedModules.add(((TypedModuleNode)module).transformToUntypedModule());
      }else{
        untypedModules.add(module);
      }
    }
    return new SystemNode(untypedModules, imports, declarations, statements, finalExpression);
  }


  @Override
  public void validate(Environment env, ValidationResult vr) {
    Environment newEnv = new Environment(env);
    ValidatorUtil.validateChildren(modules, newEnv, vr);
    ValidatorUtil.validateChildren(imports, newEnv, vr);

    for (iImport i : imports) {
      iModule modNode = newEnv.modules.get(i.getModuleName());
      if (modNode == null) {
        vr.add(new ASTErrorNode(this, "\"undeclared variable error\""));
        continue;
      }
      ClassNode classNodeFromMod = modNode.getClassNode();
      newEnv.classes.put(classNodeFromMod.className, classNodeFromMod);
    }
    ValidatorUtil.validateBadImports(this, newEnv, vr, imports);
    ValidatorUtil.validateChildren(declarations, newEnv, vr);
    ValidatorUtil.validateChildren(statements, newEnv, vr);
    this.finalExpression.validate(newEnv, vr);
  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  public void link(Map<iVariable,iVariable> module2Class, iVariable prefix) {
    List<iModule> newModules = new ArrayList<>();
    for(iModule module : modules){
      List<iModule> newlySynthesizedModules = module.synthesizeModule(module2Class, modules);
      newModules.addAll(newlySynthesizedModules);
    }
    modules.addAll(newModules);
    ValidatorUtil.linkChildren(modules, module2Class, prefix);

    // this represents a map of OldClassName, NewClassName
    Map<iVariable, iVariable> oldClassName2NewClassName = new HashMap<>();

    List<iImport> newImports = new ArrayList<>();
    for (iImport imp: imports) {
      iVariable importModuleName = imp.getModuleName();

      if (imp instanceof TypedImportNode timp) {
        iModule oldModule = null;
        for(iModule module: modules){
          if(module.getModuleName().equals(importModuleName)){
            oldModule = module;
          }
        }
       // this logically is not needed, but only cause java requires it
        if (oldModule == null){
         System.err.println("this broke even tho its valid, added this if statement to satisfy java's " +
                 "null check requirements");
         return;
        }

        iVariable renamedModName = new VariableNode(timp.getModuleName().toString() + ".into.Body");
        TypedModuleNode newMod = oldModule.assignShape(renamedModName, timp.shape);
        modules.add(newMod);

        imp = new ImportNode(renamedModName);

        module2Class.put(renamedModName, oldModule.getClassName());
        importModuleName = renamedModName;
      }
      newImports.add(imp);

      iVariable oldClassName = module2Class.get(importModuleName);
      iVariable newClassName = oldClassName.prefixName(importModuleName);

      oldClassName2NewClassName.put(oldClassName, newClassName);
    }
    this.imports = newImports;

    ValidatorUtil.linkChildren(declarations, oldClassName2NewClassName, prefix);
    ValidatorUtil.linkChildren(statements, oldClassName2NewClassName, prefix);
    finalExpression.link(oldClassName2NewClassName, prefix);
  }

  @Override
  public Optional<iType> typeCheck(Map<iVariable, iShape> SClasses, Map<iVariable, iType> TVar, TypeCheckResult tcr) {
    return Optional.empty();
  }


  public iProgram transformToProgram(){
    List<iClass> classes = new ArrayList<>();
    for(iModule m : modules){
      classes.add(((ModuleNode)m).classNode);
    }
    return new ProgramNode(classes, this.declarations,this.statements, this.finalExpression);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("(");
    for (iModule m : modules) sb.append(m.toString()).append(" ");
    for (iImport i : imports) sb.append(i.toString()).append(" ");
    for (iDeclaration dec : declarations) sb.append(dec.toString()).append(" ");
    for (iStatement stmt: statements) sb.append(stmt.toString()).append(" ");
    sb.append(this.finalExpression.toString());
    sb.append(")");
    return sb.toString();
  }
}
