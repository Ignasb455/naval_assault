package gunmayhem.core.visitor;

/** An object in the match that a {@link WorldVisitor} can be sent to. */
public interface Visitable {

    /** Call back the visitor's method for this object's own type. */
    void accept(WorldVisitor visitor);
}
