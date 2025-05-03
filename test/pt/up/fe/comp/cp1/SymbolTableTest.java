package pt.up.fe.comp.cp1;

import org.junit.Assert;
import org.junit.Test;
import pt.up.fe.comp.TestUtils;
import pt.up.fe.comp.jmm.analysis.JmmSemanticsResult;
import pt.up.fe.specs.util.SpecsIo;

import static org.junit.Assert.*;

/**
 * Test variable lookup.
 */
public class SymbolTableTest {

    static JmmSemanticsResult getSemanticsResult(String filename) {
        return TestUtils.analyse(SpecsIo.getResource("pt/up/fe/comp/cp1/" + filename));
    }

    static JmmSemanticsResult test(String filename, boolean fail) {
        var semantics = getSemanticsResult(filename);
        if (fail) {
            TestUtils.mustFail(semantics.getReports());
        } else {
            TestUtils.noErrors(semantics.getReports());
        }
        return semantics;
    }


    /**
     * Test if fields are not being accessed from static methods.
     */
    @Test
    public void NumImports() {
        var semantics = test("symboltable/Imports.jmm", false);
        assertEquals(2, semantics.getSymbolTable().getImports().size());
    }

    @Test
    public void ClassAndSuper() {
        var semantics = test("symboltable/Super.jmm", false);
        assertEquals("Super", semantics.getSymbolTable().getClassName());
        assertEquals("UltraSuper", semantics.getSymbolTable().getSuper());

    }

    @Test
    public void Fields() {
        var semantics = test("symboltable/MethodsAndFields.jmm", false);
        var fields = semantics.getSymbolTable().getFields();
        assertEquals(3, fields.size());
        var checkInt = 0;
        var checkBool = 0;
        var checkObj = 0;

        for (var f : fields) {
            switch (f.getType().getName()) {
                case "MethodsAndFields":
                    checkObj++;
                    break;
                case "boolean":
                    checkBool++;
                    break;
                case "int":
                    checkInt++;
                    break;
            }
        }
        ;
        assertEquals("Field of type int", 1, checkInt);
        assertEquals("Field of type boolean", 1, checkBool);
        assertEquals("Field of type object", 1, checkObj);

    }

    @Test
    public void Methods() {
        var semantics = test("symboltable/MethodsAndFields.jmm", false);
        var st = semantics.getSymbolTable();
        var methods = st.getMethods();
        assertEquals(5, methods.size());
        var checkInt = 0;
        var checkBool = 0;
        var checkObj = 0;
        var checkAll = 0;

        for (var m : methods) {
            var ret = st.getReturnType(m);
            var numParameters = st.getParameters(m).size();
            switch (ret.getName()) {
                case "MethodsAndFields":
                    checkObj++;
                    assertEquals("Method " + m + " parameters", 0, numParameters);
                    break;
                case "boolean":
                    checkBool++;
                    assertEquals("Method " + m + " parameters", 0, numParameters);
                    break;
                case "int":
                    if (ret.isArray()) {
                        checkAll++;
                        assertEquals("Method " + m + " parameters", 3, numParameters);
                    } else {
                        checkInt++;
                        assertEquals("Method " + m + " parameters", 0, numParameters);
                    }
                    break;

            }
        }
        ;
        assertEquals("Method with return type int", 1, checkInt);
        assertEquals("Method with return type boolean", 1, checkBool);
        assertEquals("Method with return type object", 1, checkObj);
        assertEquals("Method with three arguments", 1, checkAll);


    }

    @Test
    public void Parameters() {
        var semantics = test("symboltable/Parameters.jmm", false);
        var st = semantics.getSymbolTable();
        var methods = st.getMethods();
        assertEquals(1, methods.size());

        var parameters = st.getParameters(methods.get(0));
        assertEquals(3, parameters.size());
        assertEquals("Parameter 1", "int", parameters.get(0).getType().getName());
        assertEquals("Parameter 2", "boolean", parameters.get(1).getType().getName());
        assertEquals("Parameter 3", "Parameters", parameters.get(2).getType().getName());
    }

    @Test
    public void CustomImportsTest() {
        var semantics = test("symboltable/CustomImports.jmm", false);
        var imports = semantics.getSymbolTable().getImports();
        assertEquals("Number of imports", 5, imports.size());
        assertEquals("First import", "io", imports.get(0));
        assertEquals("Second import", "Quicksort", imports.get(1));
        assertEquals("Third import", "java.util.ArrayList", imports.get(2));
        assertEquals("Fourth import", "java.util.HashMap", imports.get(3));
        assertEquals("Fifth import", "java.util.Random", imports.get(4));
    }

    @Test
    public void FieldsInsideMethod() {
        var semantics = test("symboltable/FieldsInsideMethod.jmm", false);
        var st = semantics.getSymbolTable();
        var methods = st.getMethods();

        // Check method1 local variables
        var method1Locals = st.getLocalVariables("method1");
        assertEquals("Number of local variables in method1", 2, method1Locals.size());
        assertEquals("Local variable 1 name", "c", method1Locals.get(0).getName());
        assertEquals("Local variable 1 type", "int", method1Locals.get(0).getType().getName());
        assertTrue("Local variable 1 is array", method1Locals.get(0).getType().isArray());
        assertEquals("Local variable 2 name", "method1String", method1Locals.get(1).getName());
        assertEquals("Local variable 2 type", "String", method1Locals.get(1).getType().getName());

        var method2Locals = st.getLocalVariables("method2");
        assertEquals("Number of local variables in method2", 1, method2Locals.size());
        assertEquals("Local variable 1 name", "method2Bool", method2Locals.get(0).getName());
        assertEquals("Local variable 1 type", "bool", method2Locals.get(0).getType().getName());
    }


    @Test
    public void SymbolTypes() {
        var semantics = test("symboltable/SymbolTypes.jmm", false);
        var st = semantics.getSymbolTable();

        // Check fields
        for (var field : st.getFields()) {
            assertNotNull("Field type should not be null", field.getType());
        }

        // Check parameters
        for (var method : st.getMethods()) {
            for (var param : st.getParameters(method)) {
                assertNotNull("Parameter type should not be null", param.getType());
            }
        }

        // Check local variables
        for (var method : st.getMethods()) {
            for (var local : st.getLocalVariables(method)) {
                assertNotNull("Local variable type should not be null", local.getType());
            }
        }
    }


    @Test
    public void ImportedFields() {
        var semantics = test("symboltable/SymbolTypes.jmm", false);
        var st = semantics.getSymbolTable();
        var fieldE = st.getFields().stream()
                .filter(field -> field.getName().equals("e"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Field 'e' not found"));

        assertTrue("Field 'e' should be marked as imported", (Boolean) fieldE.getType().getObject("isImported"));
    }

    @Test
    public void ExtendedClass(){
        var semantics = test("symboltable/ExtendedClass.jmm", false);
        var st = semantics.getSymbolTable();

        Assert.assertEquals("B", st.getSuper());
        Assert.assertEquals("V should be considered Imported",true, st.getFields().get(0).getType().getObject("isImported"));
    }

    @Test
    public void VarPackages(){
        var semantics = test("symboltable/CustomImports.jmm", false);
        var st = semantics.getSymbolTable();
        var fields = st.getFields();
        assertEquals("random should be imported", true, fields.get(0).getType().getObject("isImported"));
    }
}

