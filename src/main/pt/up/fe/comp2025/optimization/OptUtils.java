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

    private final String PUT_FIELD = "putfield(";
    private final String PARENT_CLASS = "this";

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

    public String  buildPutFunction(String varCode, String rhsCode) {

        StringBuilder putFuntion = new StringBuilder();

        putFuntion.append(PUT_FIELD);
        //code.append("putfield(this,").append(varCode).append(",").append(rhs.getCode()).append(")").append(".V").append(END_STMT);
        putFuntion.append(PARENT_CLASS).append(",");
        putFuntion.append(varCode).append(",").append(rhsCode).append(")").append(".V").append(";\n");

        return putFuntion.toString();
    }


    public String toOllirType(JmmNode typeNode) {

        TYPE.checkOrThrow(typeNode);
        return toOllirType(types.convertType(typeNode));
    }

    public String toOllirType(Type type) {
        String baseType = toOllirType(type.getName());

        if (type.isArray()) {
            return ".array" + baseType;
        }

        return baseType;
    }


    private String toOllirType(String typeName) {

        String type = switch (typeName) {
            case "int" -> ".i32";
            case "boolean" -> ".bool";
            case "String" -> ".String";
            case "void" -> ".V";
            default -> "." + typeName;
        };

        return type;
    }


}
