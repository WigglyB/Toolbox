package toolbox.BEXL;

import java.util.ArrayList;
import java.util.HashMap;

public class BEXLInterpreter {
    public static boolean readAsBoolean(int[] instructions,HashMap<String,? extends Number> variableValues){
        ArrayList<Component> comps=Component.readInstructions(instructions);
        return (comps.get(0).evaluate(variableValues)>0);
    }
    public static double readAsDouble(int[] instructions,HashMap<String,? extends Number> variableValues){
        ArrayList<Component> comps=Component.readInstructions(instructions);
        return (comps.get(0).evaluate(variableValues));
    }
}
