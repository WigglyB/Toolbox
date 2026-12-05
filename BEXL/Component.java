package toolbox.BEXL;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import toolbox.ANSI;

public class Component {
    int ID;//needed, but not neccisarily set at construction
    
    int[] referenceMaterial;
    Operation operation=Operation.UNCAUGHT;
    String value;
    String literalValue;
    ArrayList<Component> references=new ArrayList<>();
    public double evaluate(HashMap<String,? extends Number> variableValues){
        if(literalValue==null){//check if it's 'value' field is literally what it is
            if(operation==Operation.CONSTANTINT||operation==Operation.CONSTANTFLOAT){
                literalValue=value.replace("#", "-");
            }
            if(operation==Operation.VARIABLE){
                literalValue=value.substring(1, value.length()-2);
            }
        }
        switch (operation) {
            case VARIABLE:
                //System.out.println(literalValue==null);
                return variableValues.get(literalValue).doubleValue();
            case CONSTANTINT:
                return Integer.valueOf(literalValue).doubleValue();
            case CONSTANTFLOAT:
                return Float.valueOf(literalValue).doubleValue();
            case CONSTANTDOUBLE:
                {
                    System.err.println("CONSTANTDOUBLE not officially supported");
                    return Double.parseDouble(literalValue);
                }
            case REDIRECT:
                return references.get(0).evaluate(variableValues);
            case SUM:
                {
                    double d=0;
                    for(Component c:references){
                        d+=c.evaluate(variableValues);
                    }
                    return d;
                }
            case DIFFERENCE:
                {
                    return references.get(0).evaluate(variableValues)-references.get(1).evaluate(variableValues);
                }
            case PRODUCT:
                {
                    double d=1;
                    for(Component c:references){
                        d*=c.evaluate(variableValues);
                    }
                    return d;
                }
            case QUOTIENT:
                {
                    return references.get(0).evaluate(variableValues)/references.get(1).evaluate(variableValues);
                }
            case MODULO:
                {
                    return references.get(0).evaluate(variableValues)%references.get(1).evaluate(variableValues);
                }
            case EQUALITY:
                {
                    double d=references.get(0).evaluate(variableValues);
                    for(Component c:references){
                        if(c.evaluate(variableValues)!=d){
                            return 0;
                        }
                    }
                    return 1;
                }
            case GREATER:
                return (references.get(0).evaluate(variableValues)>//if ref0 is greater than ref1
                    references.get(1).evaluate(variableValues)?1:0);//
            case LESS:
                return (references.get(0).evaluate(variableValues)>//if ref0 is less than ref1
                    references.get(1).evaluate(variableValues)?1:0);//
            case XOR:
                {
                    return (((references.get(0).evaluate(variableValues)>0)!=//if bool ref0
                    (references.get(1).evaluate(variableValues)>0))?1:0);//xor bool ref1
                }
            case ANY:
                {
                    for(Component c:references){
                        if(c.evaluate(variableValues)>0){
                            return 1;//true
                        }
                    }
                    return 0;//false
                }
            case ALL:
                {
                    for(Component c:references){
                        if(c.evaluate(variableValues)<=0){
                            return 0;//false
                        }
                    }
                    return 1;//true
                }
            case MAXIMUM:
                {
                    double d=references.get(0).evaluate(variableValues);
                    for(Component c:references){
                        double d1=c.evaluate(variableValues);
                        if(d1>d){
                            d=d1;
                        }
                    }
                    return d;
                }
            case MINIMUM:
                {
                    double d=references.get(0).evaluate(variableValues);
                    for(Component c:references){
                        double d1=c.evaluate(variableValues);
                        if(d1<d){
                            d=d1;
                        }
                    }
                    return d;
                }
            case ATLEAST://at least N true
                {
                    int strikes=0;
                    double targ=references.get(0).evaluate(variableValues);
                    for(int i=1;i<references.size();i++){
                        if(references.get(i).evaluate(variableValues)>0){
                            strikes++;//true
                        }
                        if(strikes>targ){
                            return 1;//true
                        }
                    }
                    return 0;//false
                }
            case ATMOST://at least N false
                {
                    int strikes=0;
                    double targ=references.get(0).evaluate(variableValues);
                    for(int i=1;i<references.size();i++){
                        if(references.get(i).evaluate(variableValues)>0){
                            strikes++;
                        }
                        if(strikes>targ){
                            return 0;
                        }
                    }
                    return 1;//false
                }
            case FROM:
                {
                    int index=Math.clamp((int)references.get(0).evaluate(variableValues),0,references.size()-2);
                    return references.get(index+1).evaluate(variableValues);
                }
            case NOT:
                {
                    return (references.get(0).evaluate(variableValues)>0?1:0);
                }
            case NEGATE:
                {
                    return -references.get(0).evaluate(variableValues);
                }
            case UNCAUGHT:
            default:
                throw new IllegalArgumentException("operation unset for component");
        }
    }
    public String toDebugString(){
        
        StringBuilder sb=new StringBuilder("[");
        if(references.size()>0){
            boolean togg=false;
            for(Component c:references){
                sb.append(((togg=!togg)?ANSI.BLUE:ANSI.GREEN)+c.value+ANSI.RESET+",");
            }
            sb.replace(sb.length()-1,sb.length(), "]");
        }else{sb.append(']');}
        return operation.nickname+":"+value+":"+sb.toString();
    }
    @Override
    public String toString() {
        
        StringBuilder sb=new StringBuilder("[");
        if(references.size()>0){
            for(Component c:references){
                sb.append(c.value+",");
            }
            sb.replace(sb.length()-1,sb.length(), "]");
        }else{sb.append(']');}
        return operation.nickname+":"+value+":"+sb.toString();
    }
    void giveID(int id){
        ID=id;
    }
    int[] asInstruction(){
        
        if((operation==Operation.CONSTANTINT||operation==Operation.CONSTANTFLOAT)&&literalValue==null){
            literalValue=value.replace("#", "-");
        }
        if(operation==Operation.VARIABLE&&literalValue==null){
            literalValue=value.substring(1, value.length()-1);
            //System.out.println("var "+literalValue+"("+value+")");
        }
        switch (operation) {
            case Operation.CONSTANTINT:
                {
                    int intval=Integer.parseInt(literalValue);
                    return new int[]{3,operation.opcode,intval};
                }
            case Operation.CONSTANTFLOAT:
                {
                    float floatval=Float.parseFloat(literalValue);
                    return new int[]{3,operation.opcode,Float.floatToIntBits(floatval)};
                }
                
            case Operation.VARIABLE:
                {
                    int[] name=literalValue.codePoints().toArray();
                    int[] code=new int[name.length+2];
                    code[0]=name.length+2;
                    code[1]=operation.opcode;
                    System.arraycopy(name, 0, code, 2, name.length);
                    return code;
                }
        
            default:
                {
                    int[] values=new int[2+references.size()];
                    values[0]=2+references.size();
                    values[1]=operation.opcode;

                    for(int i=0;i<references.size();i++){
                        values[i+2]=references.get(i).ID;
                    }
                    return values;
                }
                
        }
        
    }
    void extractReferenceMaterial(ArrayList<Component> components){
        //System.out.println(operation.nickname+":["+referenceMaterial.length+"]");
        if(operation.cons){
            switch (operation) {
                case CONSTANTDOUBLE:
                    System.err.println("constant double");
                    value="";
                    break;
                case CONSTANTFLOAT:
                    value=String.valueOf(Float.intBitsToFloat(referenceMaterial[0]));
                break;
                case CONSTANTINT:
                    value=String.valueOf(referenceMaterial[0]);
                default:
                    break;
            }
        }else if(operation==Operation.VARIABLE){
            literalValue=new String(referenceMaterial, 0, referenceMaterial.length);
        }else{
            
            for(int i=0;i<referenceMaterial.length;i++){
                references.add(components.get(referenceMaterial[i]));
            }
        }
    }
    
    public static ArrayList<Component> readInstructions(int[] instructions){
        ArrayList<Component> comps=new ArrayList<>();
        switch (instructions[0]) {
            case 1:
                {
                    {
                        int i=1;
                        while(i+instructions[i]<instructions.length){
                            Component c=new Component();
                            int fw=instructions[i];
                            c.referenceMaterial=new int[fw-2];
                            c.operation=Operation.values()[instructions[i+1]];
                            int next=i+fw;
                            i+=2;
                            int l;//nonsense, but i think it looks funny (and it accomplishes something i don't know why doesn't exist)
                            for(int j=0;i<next;l=(i++)|(j++)){
                                c.referenceMaterial[j]=instructions[i];
                            }
                            comps.add(c);
                        }
                        {//do once more for the sake of completion
                            Component c=new Component();
                            int fw=instructions[i];
                            c.referenceMaterial=new int[fw-2];
                            c.operation=Operation.values()[instructions[i+1]];
                            int next=i+fw;
                            i+=2;
                            int l;//nonsense, but i think it looks funny (and it accomplishes something i don't know why doesn't exist)
                            for(int j=0;i<next;l=(i++)|(j++)){
                                c.referenceMaterial[j]=instructions[i];
                            }
                            comps.add(c);
                        }
                    }
                    for(int i=0;i<comps.size();i++){
                        comps.get(i).extractReferenceMaterial(comps);
                    }

                }
                break;
        
            default:
                throw new IllegalArgumentException("invalid BEXL version number "+instructions[0]);
                
        }
        return comps;
    }
}
