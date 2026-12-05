package toolbox;
@Deprecated 
public interface Ownable<A extends Owner<? extends Ownable<A>>> {
    @Deprecated
    public default String getRecursiveView() {
        return "{" + this.getClass().getName() + ":" + this.toString() + "}";
    }
    @Deprecated
    public default void give(A o) {
        give(o, false);
    }
    @Deprecated
    public void give(A o, boolean echo);
    @Deprecated
    public boolean kill();
    
}
