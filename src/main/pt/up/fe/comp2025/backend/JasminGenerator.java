package pt.up.fe.comp2025.backend;


import org.specs.comp.ollir.ClassUnit;
import org.specs.comp.ollir.LiteralElement;
import org.specs.comp.ollir.Method;
import org.specs.comp.ollir.Operand;

import org.specs.comp.ollir.*;

import org.specs.comp.ollir.inst.*;
import org.specs.comp.ollir.tree.TreeNode;
import org.specs.comp.ollir.type.ClassType;
import pt.up.fe.comp.jmm.ollir.OllirResult;
import pt.up.fe.comp.jmm.report.Report;
import pt.up.fe.specs.util.classmap.FunctionClassMap;
import pt.up.fe.specs.util.exceptions.NotImplementedException;
import pt.up.fe.specs.util.utilities.StringLines;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

/**
 * Generates Jasmin code from an OllirResult.
 * <p>
 * One JasminGenerator instance per OllirResult.
 */



public class JasminGenerator {

    private static final String NL = "\n";
    private static final String TAB = "   ";

    private final OllirResult ollirResult;

    List<Report> reports;

    String code;

    private class auxStack {
        int currStackSize;
        int maxStackSize;

        public auxStack(int currStackSize, int maxStackSize) {
            this.currStackSize = currStackSize;
            this.maxStackSize = maxStackSize;
        }
        public void updateStackSize(int size) {
            this.currStackSize += size;
            if (this.currStackSize > this.maxStackSize) {
                this.maxStackSize = this.currStackSize;
            }
        }

        public void popStack(){
            updateStackSize(-1);
        }
        public void pushStack() {
            updateStackSize(1);
        }

        public void resetStackSize() {
            this.currStackSize = 0;
            this.maxStackSize = 0;
        }
    }

    private auxStack auxStack = new auxStack(0,0);

    Method currentMethod;

    private final JasminUtils types;

    private final FunctionClassMap<TreeNode, String> generators;

    //add stack to calculate max_size (keep a curr_size and a max_size)

    public JasminGenerator(OllirResult ollirResult) {
        this.ollirResult = ollirResult;

        reports = new ArrayList<>();
        code = null;
        currentMethod = null;


        types = new JasminUtils(ollirResult);


        this.generators = new FunctionClassMap<>();
        generators.put(ClassUnit.class, this::generateClassUnit);
        generators.put(Method.class, this::generateMethod);
        generators.put(AssignInstruction.class, this::generateAssign);
        generators.put(SingleOpCondInstruction.class , this::generateSingleCondOp);
        generators.put(SingleOpInstruction.class, this::generateSingleOp);
        generators.put(OpCondInstruction.class,this::generateOpCond);
        generators.put(LiteralElement.class, this::generateLiteral);
        generators.put(ArrayOperand.class,this::generateArrayOperand);
        generators.put(Operand.class, this::generateOperand);
        generators.put(UnaryOpInstruction.class, this::generateUnaryOp);
        generators.put(BinaryOpInstruction.class, this::generateBinaryOp);
        generators.put(ReturnInstruction.class, this::generateReturn);
        generators.put(CondBranchInstruction.class, this::generateCondBranchInstruction);
        generators.put(UnaryOpInstruction.class, this::generateUnaryOpInstruction);
        generators.put(GotoInstruction.class, this::generateGotoInstruction);
        generators.put(ArrayLengthInstruction.class, this::generateArrayLengthInstruction);
        generators.put(PutFieldInstruction.class, this::generatePutField);
        generators.put(GetFieldInstruction.class, this::generateGetField);
        generators.put(NewInstruction.class, this::generateNewIntruction);
        generators.put(ArrayLengthInstruction.class,this::generateArrayLength);
        generators.put(InvokeVirtualInstruction.class,this::generateInvokeVirtual);
        generators.put(InvokeStaticInstruction.class,this::generateInvokeStatic);
        generators.put(InvokeSpecialInstruction.class ,this::generateInvokeSpecial);
        generators.put(GotoInstruction.class, this::generateGoToInstruction);


    }

    private String apply(TreeNode node) {
        var code = new StringBuilder();

        // Print the corresponding OLLIR code as a comment
        code.append("; ").append(node).append(NL);

        code.append(generators.apply(node));

        return code.toString();
    }

    public List<Report> getReports() {
        return reports;
    }

    public String build() {

        // This way, build is idempotent
        if (code == null) {
            code = apply(ollirResult.getOllirClass());
        }

        return code;
    }

    private String generateArrayLength(ArrayLengthInstruction arrayLengthInstruction) {
        var code = new StringBuilder();
        code.append(apply(arrayLengthInstruction.getCaller()));
        code.append("arraylength").append(NL);
        return code.toString();
    }

    private String generateUnaryOp(UnaryOpInstruction unaryOp) {
        var code = new StringBuilder();

        return "";
    }

    private String generateInvokeSpecial(InvokeSpecialInstruction invokeSpecialInstruction) {
        StringBuilder stack = new StringBuilder();
        stack.append(generators.apply(invokeSpecialInstruction.getCaller()));
        var classPath = "";
        if(invokeSpecialInstruction.getCaller().getType() != null) {
            classPath = ((ClassType) invokeSpecialInstruction.getCaller().getType()).getName();
        }else {
            classPath = ((Operand) invokeSpecialInstruction.getCaller()).getName();

        }
        var methodName = ((LiteralElement) invokeSpecialInstruction.getMethodName()).getLiteral();
        StringBuilder opType = new StringBuilder();
        for (var op : invokeSpecialInstruction.getArguments()) {
            opType.append(types.toJasminType(op.getType()));
            stack.append(generators.apply(op));
        }
        this.auxStack.popStack();
        return stack.toString() + "invokespecial " + classPath + "/" + methodName + "(" + opType.toString() +")" + types.toJasminType(invokeSpecialInstruction.getReturnType()) + NL;
    }

    private String generateInvokeVirtual(InvokeVirtualInstruction invokeVirtualInstruction){
        StringBuilder stack = new StringBuilder();
        stack.append(generators.apply(invokeVirtualInstruction.getCaller()));
        var classPath = "";
        if(invokeVirtualInstruction.getCaller().getType() != null) {
            classPath = ((ClassType) invokeVirtualInstruction.getCaller().getType()).getName();
        }else {
            classPath = ((Operand) invokeVirtualInstruction.getCaller()).getName();

        }
        var methodName = ((LiteralElement) invokeVirtualInstruction.getMethodName()).getLiteral();
        StringBuilder opType = new StringBuilder();
        for (var op : invokeVirtualInstruction.getArguments()) {
            opType.append(types.toJasminType(op.getType()));
            stack.append(generators.apply(op));
        }
        this.auxStack.popStack();
        return stack.toString() + "invokevirtual " + classPath + "/" + methodName + "(" + opType.toString() +")" + types.toJasminType(invokeVirtualInstruction.getReturnType()) + NL;
    }

    private String generateInvokeStatic(InvokeStaticInstruction invokeStaticInstruction) {
        StringBuilder stack = new StringBuilder();
        var classPath = ((Operand) invokeStaticInstruction.getCaller()).getName();
        var methodName = ((LiteralElement) invokeStaticInstruction.getMethodName()).getLiteral();
        StringBuilder opType = new StringBuilder();
        for (var op : invokeStaticInstruction.getArguments()) {
            opType.append(types.toJasminType(op.getType()));
            stack.append(generators.apply(op));
        }
        this.auxStack.popStack();
        return stack.toString() + "invokestatic " + classPath + "/" + methodName + "(" + opType.toString() +")" + types.toJasminType(invokeStaticInstruction.getReturnType()) + NL;
    }

    private String generateGoToInstruction(GotoInstruction gotoInstruction) {
        return "goto " + gotoInstruction.getLabel() + NL;
    }
    private String generateSingleCondOp(SingleOpCondInstruction singleOpCondInstruction){
        var stack = new StringBuilder();
        StringBuilder code = new StringBuilder();
        var condition = apply(singleOpCondInstruction.getCondition().getSingleOperand());
        stack.append(condition);
        this.auxStack.popStack();
        code.append(stack).append("ifne ").append(singleOpCondInstruction.getLabel()).append(NL);

        return code.toString();
    }

    private String generateOpCond(OpCondInstruction opCondInstruction){
        var stack = new StringBuilder();
        stack.append(apply(opCondInstruction.getCondition()));
        this.auxStack.popStack();

        return stack.toString()+ "ifne " + opCondInstruction.getLabel() + NL;
    }

    private String generateNewIntruction(NewInstruction newInstruction) {

        StringBuilder code = new StringBuilder();
        for(var args : newInstruction.getArguments()) {
            code.append(generators.apply(args));
        }


        String newType = types.toJasminType(newInstruction.getCaller().getType());
        if (newType.startsWith("[")) {
            this.auxStack.popStack();
            // Handle array creation
            String arrayType = newType.substring(1); // Remove '[' to get the base type
            switch (arrayType) {
                case "I" ,  "Z" -> code.append("newarray int").append(NL); // Primitive int array
                default -> code.append("newarray ").append(arrayType).append(NL); // Object array
            }
        } else {
            var className = ((ClassType) newInstruction.getCaller().getType()).getName();
            code.append("new ").append(className).append(NL);
        }

        this.auxStack.pushStack();
        return code.toString();
    }

    private String generateGetField(GetFieldInstruction fieldInstruction) {
        var stack = new StringBuilder();
        var thisField = fieldInstruction.getOperands().get(0);
        stack.append(generators.apply(thisField));
        var target = ((Operand) fieldInstruction.getOperands().get(1)).getName();
        var className = ollirResult.getOllirClass().getClassName();
        var jasminType = types.toJasminType(fieldInstruction.getOperands().get(1).getType());

        this.auxStack.pushStack();

        return stack + "getfield " + className +"/"+target + " " + jasminType + NL;

    }

    private String generatePutField(PutFieldInstruction fieldInstruction) {
            var stack = new StringBuilder();
            var thisField = fieldInstruction.getOperands().get(0);
            stack.append(generators.apply(thisField));
            var valueField = fieldInstruction.getOperands().get(2);
            stack.append(generators.apply(valueField));

            var jasminType = types.toJasminType(fieldInstruction.getOperands().get(1).getType());
            var className = ollirResult.getOllirClass().getClassName();
            var target = ((Operand) fieldInstruction.getOperands().get(1)).getName();

            this.auxStack.popStack();

            return stack + "putfield " + className +"/"+target + " " + jasminType;

        }

        private String generateClassUnit(ClassUnit classUnit) {

        var code = new StringBuilder();

        // generate class name
        var className = ollirResult.getOllirClass().getClassName();
        code.append(".class ").append(className).append(NL).append(NL);

        var superClass = ollirResult.getOllirClass().getSuperClass();
        var fullSuperClass = "java/lang/Object";

        var fullSuperClass = (classUnit.getSuperClass() != null)? classUnit.getSuperClass() : "java/lang/Object";

        for(String i: ollirResult.getOllirClass().getImports()){
            if(i.equals(superClass) || i.endsWith(superClass)){
                fullSuperClass = i.replace(".", "/");
            }
        }

        code.append(".super ").append(fullSuperClass).append(NL);

        // generate a single constructor method
        var defaultConstructor = """
                ;default constructor
                .method public <init>()V
                    aload_0
                    invokespecial %s/<init>()V
                    return
                .end method
                """.formatted(fullSuperClass);
        code.append(defaultConstructor);

        // generate code for all other methods
        for (var method : ollirResult.getOllirClass().getMethods()) {

            // Ignore constructor, since there is always one constructor
            // that receives no arguments, and has been already added
            // previously
            if (method.isConstructMethod()) {
                continue;
            }

            code.append(apply(method));
        }

        return code.toString();
    }




    private String generateMethod(Method method) {
        //System.out.println("STARTING METHOD " + method.getMethodName());
        // set method
        currentMethod = method;

        types.setLabelCounter(0);
        this.auxStack.resetStackSize();
        //check max value of varTable

        var code = new StringBuilder();

        // calculate modifier
        var modifier = types.getModifier(method.getMethodAccessModifier());

        if(method.isStaticMethod()){
            modifier += "static ";
        }

        var methodName = method.getMethodName();

        String params = method.getParams().stream()
                .map(param -> types.getType(param.getType()))
                .collect(Collectors.joining());

        String returnType = types.getType(method.getReturnType());


        code.append("\n.method ").append(modifier);
        if (method.isStaticMethod()) {
            code.append("static ");
        }
                    code.append(methodName)
                    .append("(" + params + ")" + returnType).append(NL);

        StringBuilder params = new StringBuilder();
        for (var param : method.getParams()) {
            params.append(types.toJasminType(param.getType()));
        }

        if(currentMethod.getMethodName().equals("main")) {
            // main method has a special signature
            params.append("Ljava/lang/String;");
        }
        var returnType = types.toJasminType(method.getReturnType());

        code.append("\n.method ").append(modifier)
                .append(methodName)
                .append("(" + params.toString() + ")" + returnType).append(NL);

        // update with maxStack and maxLocals
        int maxLocals = 0;
        for( var entry : currentMethod.getVarTable().entrySet()) {
            var reg = entry.getValue();
            if (reg.getVirtualReg() > maxLocals) {
                maxLocals = reg.getVirtualReg();
            }
        }
        code.append(TAB).append(".limit stack ").append("@@STACK_LIMIT@@").append(NL);
        code.append(TAB).append(".limit locals ").append(maxLocals+1).append(NL);


        for (var inst : method.getInstructions()) {
            for (var entry : method.getLabels().entrySet()) {
                if (entry.getValue().equals(inst)) {
                    code.append(entry.getKey()).append(":").append(NL);
                }
            }
            var instCode = StringLines.getLines(apply(inst)).stream()
                    .collect(Collectors.joining(NL + TAB, TAB, NL));

            var labelsC = method.getLabels(inst).stream()
                            .map(l -> l+ ":" + NL)
                            .collect(Collectors.joining());

            code.append(labelsC);
            code.append(instCode);
        }

        // calculate max locals


        code.append(".end method\n");

        // unset method
        currentMethod = null;
        //System.out.println("ENDING METHOD " + method.getMethodName());
        String methodCode = code.toString().replace("@@STACK_LIMIT@@", String.valueOf(this.auxStack.maxStackSize));
        return methodCode;
    }

    private String generateAssign(AssignInstruction assign) {
        var code = new StringBuilder();

        // generate code for loading what's on the right
        code.append(apply(assign.getRhs()));

        // store value in the stack in destination
        var lhs = assign.getDest();

        if(lhs instanceof ArrayOperand) {

            var operand = (Operand) lhs;
            var jasminType = types.toJasminType(operand.getType());
            String prefix  = (jasminType.equals("I") || jasminType.equals("Z")) ? "iastore" : "aastore";
            this.auxStack.popStack();
            code.append(prefix).append(NL); // hardcoded for int type
            return code.toString();
        }

        if (!(lhs instanceof Operand)) {
            throw new NotImplementedException(lhs.getClass());
        }

        var operand = (Operand) lhs;

        var reg = currentMethod.getVarTable().get(operand.getName());
        var value = reg.getVirtualReg();
        var jasminType = types.toJasminType(operand.getType());
        String prefix  = (jasminType.equals("I") || jasminType.equals("Z")) ? "istore" : "astore";

        this.auxStack.popStack();

        code.append(prefix + ((value >= 0 && value <=3) ? "_" : " " )+ reg.getVirtualReg() + NL); // hardcoded for int type

        return code.toString();
    }

    private String generateSingleOp(SingleOpInstruction singleOp) {
        return apply(singleOp.getSingleOperand());
    }

    private String generateLiteral(LiteralElement literal) {
        this.auxStack.pushStack();
        switch (types.toJasminType(literal.getType())) {
            case "I" -> {
                int value = Integer.parseInt(literal.getLiteral());
                if (value >= -1 && value <= 5) {
                    return "iconst_" + (value == -1 ? "m1" : value) + NL; // Simplified range check
                } else if (value >= -128 && value < 128) {
                    return "bipush " + value + NL;
                } else if (value >= -32768 && value < 32768) {
                    return "sipush " + value + NL;
                } else {
                    return "ldc " + literal.getLiteral() + NL;
                }
            }

            case "Z" -> {
                return "iconst_" + literal.getLiteral() + NL;
            }
            default -> { return "";}
        }
    }


    private String generateArrayOperand(ArrayOperand arrayOperand) {
        var code = new StringBuilder();

        // load array
        //code.append(apply(arrayOperand.getArray()));

        var reg = currentMethod.getVarTable().get(arrayOperand.getName());
        var value = reg.getVirtualReg();
        var jasminType = types.toJasminType(arrayOperand.getType());

        this.auxStack.pushStack();
        code.append("aload" + ((value >= 0 && value <=3) ? "_" : " " )+ reg.getVirtualReg() + NL); // hardcoded for int type


        for(var child : arrayOperand.getIndexOperands()) {
            code.append(apply(child));
        }

        return code.toString();
    }

    private String generateOperand(Operand operand) {
        // get register
        var reg = currentMethod.getVarTable().get(operand.getName());
        var value = reg.getVirtualReg();
        var jasminType = types.toJasminType(operand.getType());
        String prefix  = (jasminType.equals("I") || jasminType.equals("Z")) ? "iload" : "aload";

        //f(operand instanceof ClassUnit)


        this.auxStack.pushStack();
        return  prefix + ((value >= 0 && value <=3) ? "_" : " " )+ reg.getVirtualReg() + NL; // hardcoded for int type
    }

    private String generateBinaryOp(BinaryOpInstruction binaryOp) {
        var code = new StringBuilder();

        // load values on the left and on the right
        code.append(apply(binaryOp.getLeftOperand()));
        code.append(apply(binaryOp.getRightOperand()));

        // apply operation
        var op = types.operatorToJasmin(binaryOp.getOperation().getOpType());

        code.append( op).append(NL);

        if(binaryOp.getOperation().getOpType().equals(OperationType.LTH)){
            code.append(types.toJasminLTH());
        }

        this.auxStack.popStack();this.auxStack.popStack();
        this.auxStack.pushStack();
        return code.toString();
    }

    private String generateReturn(ReturnInstruction returnInst) {
        var code = new StringBuilder();

        var returnValue = types.toJasminType(returnInst.getReturnType());

        if( returnInst.hasChildren()){
            for (var child : returnInst.getChildren()) {
                code.append(apply(child));
            }

            var returnOperand = returnInst.getOperand().get();
            if(returnOperand instanceof Operand) {
                var operandName = ((Operand) returnOperand).getName();
                if (currentMethod.getVarTable().containsKey(operandName)) {
                    code.append("areturn ").append(NL);
                    return code.toString();
                }
            }


        }

        switch (returnValue) {
            case "I", "Z" -> code.append("ireturn").append(NL);
            case "V" -> code.append("return").append(NL);
            default -> throw new NotImplementedException("Unsupported return type: " + returnValue);
        }

        if(!returnValue.equals("V")) {
            this.auxStack.popStack();
        }

        return code.toString();
    }

    private String generateCondBranchInstruction(CondBranchInstruction condBranch) {
        var code = new StringBuilder();

        code.append(apply(condBranch.getCondition()));

        var label = condBranch.getLabel();
        code.append("ifne ").append(label).append(NL);

        return code.toString();
    }

    private String generateUnaryOpInstruction(UnaryOpInstruction unaryOp) {
        var code = new StringBuilder();

        code.append(apply(unaryOp.getOperand()));

        code.append("iconst_1").append(NL);
        code.append("ixor").append(NL);
        
        return code.toString();
    }

    private String generateGotoInstruction(GotoInstruction gotoInst) {
        return "goto " + gotoInst.getLabel();
    }

      private String generateArrayLengthInstruction(ArrayLengthInstruction inst) {
        return apply(inst.getOperands().getFirst()) + "arraylength" + NL;
    }
}