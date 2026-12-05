package toolbox.BEXL;

public enum Operation{
    CONSTANTINT(0,"INT"),
    CONSTANTFLOAT(1,"FLT"),
    VARIABLE(2,"VAR"),
    SUM(3,"ADD"),
    DIFFERENCE(4,"SUB"),
    PRODUCT(5,"MUL"),
    QUOTIENT(6,"DIV"),
    MODULO(7,"MOD"),
    EQUALITY(8,"EQU"),
    GREATER(9,"GRT"),
    LESS(10,"LST"),
    XOR(11,"XOR"),
    ANY(12,"ANY"),
    ALL(13,"ALL"),
    MAXIMUM(14,"MAX"),
    MINIMUM(15,"MIN"),
    ATLEAST(16,"BND"),
    ATMOST(17,"BUF"),
    FROM(18,"IDX"),
    NOT(19,"NOT"),
    NEGATE(20,"NEG"),
    REDIRECT(-1,"RDR"),//before fully compiled, we can cut out redirects
    UNCAUGHT(-2,"???"),//for debugging
    CONSTANTDOUBLE(-3,"DBL");//no. it works, but no.
    final int opcode;
    final String nickname;
    
    final boolean cons;
    private Operation(int opcode,String nickname){
        this.opcode=opcode;
        this.nickname=nickname;
        if(opcode==0||opcode==1||opcode==-3){
            cons=true;
        }else{
            cons=false;
        }
    }
    
    private static Operation[] OPCODES=new Operation[21];
    static {
        for (Operation op : values()) {
            if (op.opcode >= 0) {
                OPCODES[op.opcode] = op;
            }
        }
    }
    public static Operation getByOpcode(int opcode) {
        if (opcode < 0 || opcode >= OPCODES.length || OPCODES[opcode] == null) {
            throw new IllegalArgumentException("Invalid opcode: " + opcode);
        }
        return OPCODES[opcode];
    }
    
}
