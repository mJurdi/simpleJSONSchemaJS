package madJesters.schematics;

public class Metadata {

    private String name;
    private String extend;
    private String description;
    private Object readACL;
    private Object writeACL;

    public Metadata(String name, String description, String extend, Object readACL, Object writeACL) {
        this.name = name;
        this.extend = extend;
        this.description = description;
        this.readACL = readACL;
        this.writeACL = writeACL;
    }

    public String getName() {
        return name;
    }

    public String getExtend() {
        return extend;
    }

    public String getDescription() {
        return description;
    }

    public Object getReadACL() {
        return readACL;
    }

    public Object getWriteACL() {
        return writeACL;
    }
}
