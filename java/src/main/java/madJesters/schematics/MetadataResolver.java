package madJesters.schematics;

import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.Map;

public class MetadataResolver {

    public Metadata resolveMetadata(String schemaName, Map<String,Object> schema) throws InvalidSchemaException{

        String description = String.valueOf(schema.get(SyntaxKissDyftv4.description));

        String extend = null;
        if(schema.containsKey(SyntaxKissDyftv4.extend)) {
            if(! (schema.get(SyntaxKissDyftv4.extend) instanceof String)){
                throw new InvalidSchemaException("Schema lacks an id ");
            }
            extend = (String) schema.get(SyntaxKissDyftv4.extend);
        }
        Object readACL = null;
        Object writeACL = null;

        if(schema.containsKey(SyntaxKissDyftv4.readACL)){
            readACL = schema.get(SyntaxKissDyftv4.readACL);
            Factory.getInstance().getSchemaValidator().getAclVisitor().validateSyntax(readACL);
        }else{
            readACL = "nobody";
        }
        if(schema.containsKey(SyntaxKissDyftv4.writeACL)){
            writeACL = schema.get(SyntaxKissDyftv4.writeACL);
            Factory.getInstance().getSchemaValidator().getAclVisitor().validateSyntax(writeACL);
        }else{
            writeACL = "nobody";
        }

        Metadata meta = new Metadata(schemaName,description, extend,readACL,writeACL);
        return meta;
    }
}
