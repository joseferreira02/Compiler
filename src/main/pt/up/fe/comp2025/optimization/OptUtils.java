package pt.up.fe.comp2025.optimization;

import pt.up.fe.comp.jmm.analysis.table.Type;
import pt.up.fe.comp.jmm.ast.JmmNode;
import pt.up.fe.comp2025.ast.TypeUtils;
import pt.up.fe.specs.util.collections.AccumulatorMap;
import pt.up.fe.specs.util.exceptions.NotImplementedException;

import static pt.up.fe.comp2025.ast.Kind.TYPE;

/**
 * Utility methods related to the optimization middle-end.
 */
public class OptUtils {


    private final AccumulatorMap<String> temporaries;

    private final TypeUtils types;

    public OptUtils(TypeUtils types) {
        this.types = types;
        this.temporaries = new AccumulatorMap<>();
    }


    public String nextTemp() {

        return nextTemp("tmp");
    }

    public String nextTemp(String prefix) {

        // Subtract 1 because the base is 1
        var nextTempNum = temporaries.add(prefix) - 1;

        return prefix + nextTempNum;
    }


    public String toOllirType(JmmNode typeNode) {

        TYPE.checkOrThrow(typeNode);
//check if array to store the type
        return toOllirType(types.convertType(typeNode));
    }

    public String toOllirType(Type type) {
        if (type == null) {
            return ".V"; // Default to void if type is null
        }
        
        StringBuilder typeBuilder = new StringBuilder();
        
        // Handle array type
        if (type.isArray()) {
            typeBuilder.append(".array");
        }
        
        // Handle the base type name
        String typeName = type.getName();
        switch (typeName) {
            case "int":
                typeBuilder.append(".i32");
                break;
            case "boolean":
                typeBuilder.append(".bool");
                break;
            case "String":
                typeBuilder.append(".String");
                break;
            case "void":
                typeBuilder.append(".V");
                break;
            default:
                // For class types or unknown types
                typeBuilder.append(".").append(typeName);
                break;
        }
        
        return typeBuilder.toString();
    }

    private String toOllirType(String typeName) {

        String type = "." + switch (typeName) {
            case "int" -> "i32";
            case "boolean" -> "bool";
            case "String" -> "String";
            case "void" -> "V";
            default -> throw new NotImplementedException(typeName); //nome da classe
        };

        return type;
    }


}
