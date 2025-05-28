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

    public JasminUtils(OllirResult ollirResult) {
        // Can be useful to have if you expand this class with more methods
        this.ollirResult = ollirResult;
    }


    public String getModifier(AccessModifier accessModifier) {
        return accessModifier != AccessModifier.DEFAULT ?
                accessModifier.name().toLowerCase() + " " :
                "";
    }

    public String getType(Type type) {
        if (type instanceof BuiltinType bType) {
            return switch (bType.getKind()) {
                case BOOLEAN -> "Z";
                case INT32 -> "I";
                case VOID -> "V";
                case STRING -> "Ljava/lang/String;";
            };
        }

        if (type instanceof ArrayType arrayType) {
            return "[" + getType(arrayType.getElementType());
        }

        if (type instanceof ClassType classType) {
            String _class = null;
            if(classType.getName().equals(ollirResult.getOllirClass().getClassName()))
                _class = classType.getName();
            else{
                for(String i : ollirResult.getOllirClass().getImports()){
                    if(i.equals(classType.getName()) || i.endsWith("." + classType.getName())){
                        _class = i.replace(".", "/");
                        break;
                    }
                }
                return "L" + _class + ";";
            }
        }

        throw new NotImplementedException("Unsupported type: " + type);
    }
}
