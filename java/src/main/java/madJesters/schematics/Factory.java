package madJesters.schematics;

public class Factory {

    private static Factory factory;
    private static Object LOCK = new Object();
    private MetadataResolver metadataResolver;
    private SchemaLoader schemaParser;
    private SchemaValidator schemaValidator;

    public static Factory getInstance(){
        if(factory == null) {
            synchronized (LOCK) {
                if(factory == null)
                    factory = new Factory();

            }
        }
        return factory;
    }

    public Factory(){
        metadataResolver = new MetadataResolver();
        schemaParser = new SchemaLoader();
        schemaValidator = new SchemaValidator();
    }

    public MetadataResolver getMetadataResolver() {
        return metadataResolver;
    }

    public SchemaValidator getSchemaValidator() {
        return schemaValidator;
    }

}
