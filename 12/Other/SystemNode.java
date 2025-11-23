import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
    this.synthesize(module2Class);

    ValidatorUtil.linkChildren(modules, module2Class, prefix);

    // this represents a map of OldClassName, NewClassName
    Map<iVariable, iVariable> oldClassName2NewClassName = ValidatorUtil.buildNewClassnames(module2Class, imports);
    ValidatorUtil.linkChildren(declarations, oldClassName2NewClassName, prefix);
    ValidatorUtil.linkChildren(statements, oldClassName2NewClassName, prefix);
    finalExpression.link(oldClassName2NewClassName, prefix);
  }

  private void synthesize(Map<iVariable, iVariable> module2Class ){
    // requirement for a module to be synthesized is:
    // 1. used at any point via an import
    List<iModule> allSyntheziedModulesUsedInSystemBodyAndModules = new ArrayList<>();
    for(iModule module : modules){
      List<iModule> newlySynthesizedModulesUsedInIteratedModule = module.synthesizeModule(module2Class, modules);
      allSyntheziedModulesUsedInSystemBodyAndModules.addAll(newlySynthesizedModulesUsedInIteratedModule);
    }

    List<iImport> synthesizedSystemBodyImports = new ArrayList<>();
    ValidatorUtil.synthesizeBody(module2Class, modules, allSyntheziedModulesUsedInSystemBodyAndModules, imports, synthesizedSystemBodyImports, new VariableNode("Body"));

    this.imports = synthesizedSystemBodyImports;
    this.modules.addAll(allSyntheziedModulesUsedInSystemBodyAndModules);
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

  public void printSynthesizedModules(){
    Set<iModule> moduleNames = new HashSet<>();
    System.out.print("[");
    for (int i = 0; i < modules.size(); i++) {
      if (!moduleNames.contains(modules.get(i))) {
        System.out.print("\"" + modules.get(i).getModuleName() + "\"");
        if (i != modules.size() - 1) {
          System.out.print(",");
        }
        moduleNames.add(modules.get(i));
      }
    }
    System.out.print("]");
  }
}
