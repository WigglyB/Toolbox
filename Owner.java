package toolbox;


import java.util.Collection;
@Deprecated 
public interface Owner<A extends Ownable<? extends Owner<A>>> {
    
    @Deprecated
    public default void recieve(A o) {
        recieve(o, false);
    }
    @Deprecated
    public void recieve(A o, boolean echo);
    @Deprecated
    public Collection<A> getOwned();
    @Deprecated
    public <T extends A> Collection<T> getOwnedOfType(Class<T> tClass);
    @Deprecated
    public <T extends A> Collection<T> getOwnedOfType(T refrence);
    @Deprecated
    public default String getRecursiveView() {
        StringBuilder builder = new StringBuilder("[");
        for (A o : getOwned()) {
            builder.append(o.getRecursiveView());
            builder.append(",");
        }
        if (builder.length() > 1) {
            builder.replace(builder.length() - 1, builder.length(), "]");
        } else {
            builder.append("]");
        }
        return builder.toString();
    }
    
}
