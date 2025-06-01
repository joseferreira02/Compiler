package pt.up.fe.comp2025.backend;

import org.specs.comp.ollir.*;
import org.specs.comp.ollir.type.*;
import pt.up.fe.comp.jmm.ollir.OllirResult;
import pt.up.fe.specs.util.SpecsCheck;
import pt.up.fe.specs.util.exceptions.NotImplementedException;

import java.util.HashMap;
import java.util.Map;

public class JasminUtils {

    private final OllirResult ollirResult;
    private int labelCounter = 0;

    public JasminUtils(OllirResult ollirResult) {
        // Can be useful to have if you expand this class with more methods
        this.ollirResult = ollirResult;


    }

    public void setLabelCounter(int labelCounter) {
        this.labelCounter = labelCounter;
    }

    public String getModifier(AccessModifier accessModifier) {
        return accessModifier != AccessModifier.DEFAULT ?
                accessModifier.name().toLowerCase() + " " :
                "";
    }


    public String operatorToJasmin(OperationType operator) {
        switch (operator) {
            case ADD -> {
                return "iadd";
            }
            case SUB -> {
                return "isub";
            }
            case MUL -> {
                return "imul";
            }
            case DIV -> {
                return "idiv";
            }
            case AND -> {
                return "iand";
            }
            case EQ -> {
                return "if_icmpeq";
            }
            case NEQ -> {
                return "if_icmpne";
            }
            case LTH, GTE -> {
                return "";
            }
            default -> throw new NotImplementedException("Operator not implemented: " + operator);
        }
    }
    
    public String toJasminLTH(){
        StringBuilder code = new StringBuilder();
        code.append("if_icmplt j_true_").append(labelCounter).append("\n").append("iconst_0").append("\n")
                .append("goto j_end_").append(labelCounter).append("\n")
                .append("j_true_").append(labelCounter).append(":").append("\n")
                .append("iconst_1").append("\n")
                .append("j_end_").append(labelCounter).append(":").append("\n");
        labelCounter += 1;
        return code.toString();
    }

    public String toJasminType(Type ollirType) {
        // After
        // ollirType.getTypeName() == null

        if(ollirType instanceof ArrayType arrayType) {
            return  "[" + toJasminType(arrayType.getElementType());
        }

        if(ollirType instanceof BuiltinType builtinType){
            switch (builtinType.toString()){
                case "VOID" -> {
                    return "V";
                }
                case "INT32" -> {
                    return "I";
                }
                case "BOOLEAN" -> {
                    return "Z";
                }
            }
        }
        return "";
    }
}

