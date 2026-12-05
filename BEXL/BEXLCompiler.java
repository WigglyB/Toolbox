package toolbox.BEXL;

import java.util.ArrayList;

import java.util.Comparator;
import java.util.HashMap;

import java.util.Stack;

import toolbox.ANSI;

public class BEXLCompiler {
    //for when i was testing it outside of toolbox
    /*
    public static void main(String[] args) throws IOException{
        
        
        
        
        System.out.println("---------------------------------------------------------------------------------------------------------------");
        CompilerComponent[] compdis=hm.values().toArray(new CompilerComponent[hm.size()]);
        for(CompilerComponent c:compdis){
            System.out.println(c);
        }
        System.out.println("---------------------------------------------------------------------------------------------------------------");
        
        //* 
        for(CompilerComponent c:comps){
            System.out.println(c);
        }
        //* /

        
        boolean toggler=false;
        System.out.println();
        for(int instruction:instructionSet){
            System.out.print(((toggler=!toggler)?RED:BLUE)+""+instruction+RESET+",");
        }
       
    }
     */

    public static int[] CompileAsInts(String s){
        String hub=step2(step1(s));//clean and prep text
        //System.out.println(ANSI.GREEN+hub+ANSI.RESET);
        //System.out.println("-----------------------------------------------");
        HashMap<String,Component> hm=new HashMap<>();//create map for text -> component

        step3(hub,hm);//split text into said components, filling the map
        //for(Component c:hm.values()){
        //    System.out.println(c.toDebugString());
        //}
        //System.out.println("-----------------------------------------------");
        ArrayList<Component> comps= step4(hub, hm);//move components into an ArrayList, organizing and trimming the set
        //for(Component c:comps){
        //    System.out.println(c.toDebugString());
        //}
        //System.out.println("-----------------------------------------------");
        int[] instructionSet=step5(comps);//convert the components into an int[]
        
        return  instructionSet;//return the int[]
    }

    

    static String step1(String input){//get rid of comments and whitespace
        StringBuilder sb=new StringBuilder();
        char[] chars=input.toCharArray();
        boolean commented=false;
        for(int i=0;i<chars.length;i++){
            char c=chars[i];
            if(c == '\n'){//new line
                commented=false;
                continue;
            }
            if(c == '#'){//comment
                commented=true;
                continue;
            }
            if(!commented){
                switch (c) {
                    case ' ':
                    case '\r':
                    case '\t':
                        break;
                    default:
                        sb.append(c);
                        break;
                }
            }
        }
        return sb.toString();
    }
    
    static void InsertRecursiveStep2(ArrayList<Integer> todo,StringBuilder sb,int i){
        
        if(todo.contains(i)){
            //System.out.println("inserted )");
            sb.append(')');
            todo.remove((Integer)i);
            InsertRecursiveStep2(todo, sb, i);
        }
    }
    //checks for some errors, then puts some implied parenthesis
    static String step2(String input) throws IllegalArgumentException{
        char[] chars=input.toCharArray();
        Stack<Character> deepness=new Stack<>();
        for(int i=0;i<chars.length;i++){
            if(chars[i]=='[' || chars[i]=='('){
                deepness.push(chars[i]);
            }
            if(chars[i]==']'){
                if('['!=deepness.peek()){
                    throw new IllegalArgumentException("malformed []");
                }
                else{
                    deepness.pop();
                }
            }
            if(chars[i]==')'){
                if('('!=deepness.peek()){
                    throw new IllegalArgumentException("malformed ()");
                }else{
                    deepness.pop();
                }
            }
        }
        StringBuilder sb=new StringBuilder();
        boolean readingVar=false;
        {
            char prev='(';
            ArrayList<Integer> todo=new ArrayList<>();
            for(int i=0;i<chars.length;i++){
                char c=chars[i];
                

                if(c=='$'){
                    if(readingVar){
                        sb.append("$)");
                        readingVar=false;
                    }else{
                        sb.append("($");
                        readingVar=true;
                    }
                }else{
                    if(c=='-'&&(prev == '(' ||
                        prev == '+' ||
                        prev == '-' ||
                        prev == '*' ||
                        prev == '/' ||
                        prev == '!' ||
                        prev == '&' ||
                        prev == '|' ||
                        prev == '^' ||
                        prev == '>' ||
                        prev == '<' ||
                        prev == '=' ||
                        prev == '%')){
                            if(i==chars.length-1){
                                throw new IllegalArgumentException("hanging unary minus");
                            }
                            switch (chars[i+1]) {
                                case '1':
                                case '2':
                                case '3':
                                case '4':
                                case '5':
                                case '6':
                                case '7':
                                case '8':
                                case '9':
                                case '0'://digit
                                {
                                    sb.append("(#");
                                    
                                    int todoIndex=chars.length;
                                    for(int j=i+1;j<chars.length;j++){
                                        if(chars[j]-'0'<0||chars[j]-'0'>9){//out of bounds
                                            todoIndex=j;
                                            break;
                                        }
                                    }
                                    todo.add(todoIndex);
                                }
                                    break;
                                case '$'://variable
                                {
                                    sb.append("(#");
                                    
                                    int todoIndex=chars.length;
                                    for(int j=i+2;j<chars.length;j++){
                                        if(chars[j]=='$'){
                                            todoIndex=j+1;
                                            break;
                                        }
                                    }
                                    todo.add(todoIndex);
                                }
                                break;
                                case '('://parenthesised thing
                                {
                                    sb.append("(#");
                                    int metaDepth=0;
                                    int todoIndex=chars.length;
                                    for(int j=i+1;j<chars.length;j++){
                                        if(chars[j]=='('){
                                            metaDepth++;
                                            
                                        }
                                        if(chars[j]==')'){
                                            metaDepth--;
                                        }
                                        if(metaDepth==0){
                                            todoIndex=j;
                                            break;
                                        }
                                    }
                                    todo.add(todoIndex);
                                }
                                break;
                            
                                default:
                                    break;
                            }
                            
                            
                            
                    }else if(c=='!'){
                        sb.append("(!");
                        int metaDepth=0;
                        int todoIndex=chars.length;
                        for(int j=i;j<chars.length;j++){
                            if(chars[j]=='('){
                                metaDepth++;
                            }
                            if(chars[j]==')'){
                                metaDepth--;
                            }
                            if(metaDepth<=0){
                                if(chars[j]=='|'||chars[j]=='&'||chars[j]=='^'||metaDepth<0){
                                    todoIndex=j;
                                    break;
                                }
                            }
                        }
                        todo.add(todoIndex);
                    }else{
                        sb.append(c);
                    }

                }
                InsertRecursiveStep2(todo, sb, i+1);
                prev=c;

            }
        }
        return sb.toString();
    }
    
    private static final char[] operations = new char[]{'/', '*', '%', '-', '+', '<', '>', '=', '&', '^', '|'};//sorted in order of how to slice it for order of operations, it works, idk why, it might be like the ICBIC sort, where two errors fix each other
    //seperate method from step3 because it is on the bulky side, and is comparable to foreshadowing, in that it feels like a tangent, until it becomes very important quite a bit later
    static Operation getListOperation(char signal, boolean hasParam) throws IllegalArgumentException{//gets the Operation type for a list op
        if(hasParam){
            switch (signal) {
                case '*':
                    return Operation.FROM;
                case '&':
                    return Operation.ATMOST;
                case '|':
                    return Operation.ATLEAST;
                default:
                    throw new IllegalArgumentException("unkown parametered list operator");
            }
        }
        switch (signal) {
            case '*':
                return Operation.PRODUCT;
            case '+':
                return Operation.SUM;
            case '|':
                return Operation.ANY;
            case '&':
                return Operation.ALL;
            case '^':
                return Operation.XOR;
            case '=':
                return Operation.EQUALITY;
            case '>':
                return Operation.MAXIMUM;
            case '<':
                return Operation.MINIMUM;
            
            default:
                throw new IllegalArgumentException("unkown list operator");
        }
    }
    //split String into components
    static Component step3(String input, HashMap<String, Component> functions) throws IllegalArgumentException{
        CompilerComponent myComponent;
        if(functions.get(input)==null){
            myComponent=new CompilerComponent(input);
            functions.put(input, myComponent);
        }else{
            return functions.get(input);
        }
        //System.out.println(input);
        if(input.matches("#?\\d+(\\.\\d+)?")){//it is a number
            if(input.matches("#?\\d+")){//is it an integer?
                myComponent.operation=Operation.CONSTANTINT;
            }else{
                myComponent.operation=Operation.CONSTANTFLOAT;
            }
            return myComponent;
        }
        boolean listop=false;
        boolean paramListop=false;
        switch (input.charAt(0)) {
            case '*':
            case '|':
            case '&':
                if(input.charAt(1)==input.charAt(0)){
                    paramListop=true;
                }
            case '^':
            case '+':
            case '=':
            case '>':
            case '<':
                listop=true;
                //System.out.println("list");
                break;
            case '$':
                if(input.charAt(input.length()-1)=='$'){//then it is a var, cause the only other legal situation where this would appear in uncompiled is if an expression starts with a var, and ends with a different var, but step2 wraps any var into it's own expression
                    myComponent.operation=Operation.VARIABLE;
                    return myComponent;
                }
                throw new IllegalArgumentException("broken var");
            case '!':
                myComponent.operation=Operation.NOT;
                myComponent.references.add(step3(input.substring(1),functions));
                return myComponent;
            case '#':
                myComponent.operation=Operation.NEGATE;
                myComponent.references.add(step3(input.substring(1),functions));
                return myComponent;
            default:
                break;
        }


        
        if(listop){
            myComponent.operation=getListOperation(input.charAt(0), paramListop);
            int listBeginIndex=-1;
            char[] chars=input.toCharArray();
            if(!input.endsWith("]"))
                throw new IllegalArgumentException("missing ]");
            if(chars[1]=='['){//short list op
                listBeginIndex=2;
                
            }else if(paramListop)
            {
                int depth=0;
                StringBuilder sb=new StringBuilder();
                for(int i=2;i<chars.length-1;i++){
                    if(chars[i]=='['&&depth==0){
                        listBeginIndex=i+1;
                        break;
                    }else{
                        sb.append(chars[i]);//collect the parameter as it finds the starting index
                    }
                    if(chars[i]=='('){
                        depth++;
                    }
                    if(chars[i]==')'){
                        depth--;
                    }
                }
                if(listBeginIndex==-1){
                    throw new IllegalArgumentException("missing [");
                }
                String S=sb.toString();
                myComponent.references.add(step3(S,functions));//the parameter should be the first reference

            }else{
                throw new IllegalArgumentException("maleformed list operator");
            }
            {
                //System.out.print(BLUE);
                int depth=0;
                StringBuilder sb=new StringBuilder();
                for(int i=listBeginIndex;i<chars.length-1;i++){
                    if(depth==0 && chars[i]==','){
                        String S=sb.toString();
                        //System.out.print(RESET);
                        myComponent.references.add(step3(S,functions));
                        //System.out.print(BLUE);
                        sb=new StringBuilder();
                    }else{
                        //System.out.print(chars[i]);
                        sb.append(chars[i]);
                    }
                    if(chars[i]=='(' || chars[i]=='['){
                        depth++;
                        continue;
                    }
                    if(chars[i]==')' || chars[i]==']'){
                        depth--;
                        if(depth<0){
                            throw new IllegalArgumentException("[] closed prematurely");
                        }
                        continue;
                    }
                }
                String S=sb.toString();
                //System.out.print(RESET);
                myComponent.references.add(step3(S,functions));
            }
            //System.out.println(RESET);
            return myComponent;
        }else{
            char[] chars=input.toCharArray();
            int depth=0;
            StringBuilder sb=new StringBuilder();

            if(chars[0]=='('&&chars[chars.length-1]==')'){//detect if wrapped
                boolean wrapped=true;
                for(int i=1;i<chars.length-1;i++){//check all but beginning and end
                    sb.append(chars[i]);
                    if(chars[i]=='('){
                        depth++;//going deeper
                    }
                    if(chars[i]==')'){//going shallower
                        depth--;
                        if(depth==-1){//above initial depth, aka, closing spot for initial parentesis
                            wrapped=false;
                            break;//can break, cause the sb is now found to be useless
                        }
                    }
                }
                if(wrapped){//simply wrapped, so unwrap it (side product of loop), then pass onto next recursion
                    String S=sb.toString();
                    //System.out.println("unwraped "+input);
                    myComponent.operation=Operation.REDIRECT;
                    myComponent.references.add(step3(S,functions));
                    return myComponent;
                }
                //reset some stuff
                sb=new StringBuilder();
                depth=0;
            }
            int priorityOPLoc=-1;
            int priorityOPID=0;
            for(int i=0;i<chars.length;i++){
                char c=chars[i];
                if(c==')'||c==']'){
                    depth--;
                }else
                if(depth==0){
                    for(int j=priorityOPID;j<operations.length;j++){
                        if(c==operations[j]){
                            priorityOPID=j;
                            priorityOPLoc=i;
                            break;
                        }
                    }
                }
                if(c=='('||c=='['){
                    depth++;
                }
            }
            if(priorityOPLoc==-1){//no operation found
                throw new IllegalArgumentException("no operator found when one is expected");
            }
            switch (operations[priorityOPID]) {
                case '|':
                    myComponent.operation=Operation.ANY;
                    break;
                case '&':
                    myComponent.operation=Operation.ALL;
                    break;
                case '+':
                    myComponent.operation=Operation.SUM;
                    break;
                case '-':
                    myComponent.operation=Operation.DIFFERENCE;
                    break;
                case '*':
                    myComponent.operation=Operation.PRODUCT;
                    break;
                case '/':
                    myComponent.operation=Operation.QUOTIENT;
                    break;
                case '%':
                    myComponent.operation=Operation.MODULO;
                    break;
                case '>':
                    myComponent.operation=Operation.GREATER;
                    break;
                case '<':
                    myComponent.operation=Operation.LESS;
                    break;
                case '=':
                    myComponent.operation=Operation.EQUALITY;
                    break;
                case '^':
                    myComponent.operation=Operation.XOR;
                    break;
                default:
                    throw new IllegalArgumentException("invalid operator");
            }
            
            for(int i=0;i<priorityOPLoc;i++){
                sb.append(chars[i]);
            }
            
            String S=sb.toString();
            myComponent.references.add(step3(S,functions));
            sb=new StringBuilder();
            for(int i=priorityOPLoc+1;i<chars.length;i++){
                sb.append(chars[i]);
            }
            S=sb.toString();
            myComponent.references.add(step3(S,functions));
            return myComponent;
        }
    }

    static ArrayList<Component> step4(String hub,HashMap<String, Component> functions){//clean out some stuff

        while(functions.get(hub).operation==Operation.REDIRECT){
            Component c=functions.get(hub);
            functions.put(hub, c.references.getFirst());//sets the hub function to whatever it redirects to
        }
        
        ArrayList<Component> expressions=new ArrayList<>();
        expressions.addAll(functions.values());
        for(int i=0;i<expressions.size();i++){
            ((CompilerComponent) expressions.get(i)).trim();
        }
        ((CompilerComponent) functions.get(hub)).check(0);
        for(int i=0;i<expressions.size();i++){
            if(!((CompilerComponent) expressions.get(i)).checked){
                expressions.remove(i);
                i--;
            }
        }
        expressions.sort(CompilerComponent.DEPTHCOMPARATOR);//sort by depth, so that the hub is on top
        return expressions;
    }

    static int[] step5(ArrayList<Component> expressions){
        
        for(int i=0;i<expressions.size();i++){
            expressions.get(i).giveID(i);
        }
        ArrayList<int[]> instructions=new ArrayList<>();
        int headcount=1;//starts at 1 because version
        
        for(int i=0;i<expressions.size();i++){
            int[] code=expressions.get(i).asInstruction();
            instructions.add(code);
            headcount+=code.length;
        }
        int[] output=new int[headcount];
        int currentSlot=1;
        output[0]=1;//file formatting version
        int[][] instSet=instructions.toArray(new int[instructions.size()][]);
        for(int i=0;i<instSet.length;i++){
            for(int j=0;j<instSet[i].length;j++){
                output[currentSlot]=instSet[i][j];
                currentSlot++;
            }
        }
        return output;
    }
}

class CompilerComponent extends Component{
    public static final Comparator<Component> DEPTHCOMPARATOR=new Comparator<Component>() {

        @Override
        public int compare(Component arg0, Component arg1) {
            return Integer.compare(((CompilerComponent)arg0).depth, ((CompilerComponent)arg1).depth);
        }
        
    };

    boolean checked=false;//step4
    int depth=-1;//step4
    //int ID;//step5
    

    
    public CompilerComponent(String s){
        value=s;
    }
    

    public void check(int depth){
        checked=true;
        if(this.depth==-1||depth<this.depth){
            this.depth=depth;
        }
        for(Component c:references){
            if(c instanceof CompilerComponent){
                ((CompilerComponent)c).check(depth+1);
            }
        }
    }
    public void trim(){
        for(int i=0;i<references.size();i++){
            if(references.get(i).operation==Operation.REDIRECT){
                references.addAll(references.get(i).references);
                references.remove(i);
                i--;
            }
        }
    }
    
    

    
}