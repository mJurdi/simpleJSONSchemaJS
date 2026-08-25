package madJesters.schematics;

import madJesters.schematics.syntax.SyntaxKissDyftv4;
import madJesters.schematics.validation.type.TypeValidationVisitor;

import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;

public class Schematics {

    private final Map<String, Schema> schemas = new HashMap<String, Schema>();
    private String basePath;
    private SchemaLoader schemaLoader;

    public Schematics(String basePath){
        if(basePath.endsWith("/")){
            this.basePath = basePath;
        }else{
            this.basePath = basePath.concat("/");
        }
        this.schemaLoader = new SchemaLoader();
    }

    public Schema addSchema(String name) throws FileNotFoundException, InvalidSchemaException {
        Schema schema;

        if (schemas.containsKey(name)) {
            return getSchema(name);
        }

        Map<String, Object> schemaObj = this.schemaLoader.loadSchema(basePath,name);
        Metadata metadata = Factory.getInstance().getMetadataResolver().resolveMetadata(name, schemaObj);

        Map<String, Object> parsedDFields = new HashMap<>();
        Map<String, Object> parsedSections = null;
        if (schemaObj.containsKey(SyntaxKissDyftv4.fields) && schemaObj.get(SyntaxKissDyftv4.fields) instanceof Map)
            parsedDFields = (Map<String,Object>)schemaObj.get(SyntaxKissDyftv4.fields);

        if (schemaObj.containsKey(SyntaxKissDyftv4.sections) && schemaObj.get(SyntaxKissDyftv4.sections) instanceof Map)
            parsedSections = (Map<String, Object>) schemaObj.get(SyntaxKissDyftv4.sections);

        if (parsedDFields == null && parsedSections == null) {
            throw new InvalidSchemaException("Schema does not have fields or sections");
        }

        Map<String, Object> dFields = null;
        Map<String, Object> sections = null;

        if (metadata.getExtend() != null) {
            Schema parent = addSchema(metadata.getExtend());
            if (parent.getDefaultFields() != null) {
                dFields = new HashMap<>();
                dFields.putAll(parent.getDefaultFields());
                if(parsedDFields != null)
                    dFields.putAll(parsedDFields);
            }
            if (parent.getSections() != null) {
                sections = new HashMap<>();
                sections.putAll(parent.getSections());
            }
        }else{
            dFields = parsedDFields;
        }

        //part that merges parent section with child sections or if no extend then it's just the parsed sections
        if (sections != null) {
            for (String sectionName : sections.keySet()) {
                if (!(sections.get(sectionName) instanceof Map)) {
                    throw new InvalidSchemaException("Invalid section ".concat(sectionName).concat(" for schema ").concat(name));
                }
                Map<String, Object> section = (Map<String, Object>) sections.get(sectionName);
                if (!section.containsKey(SyntaxKissDyftv4.fields) || !(section.get(SyntaxKissDyftv4.fields) instanceof Map)) {
                    throw new InvalidSchemaException("Invalid section ".concat(sectionName).concat(" for schema ").concat(name));
                }

                if (parsedSections != null) {
                    if (parsedSections.containsKey(sectionName)) {
                        Map<String, Object> parsedSection = (Map<String, Object>) parsedSections.get(sectionName);
                        if (!parsedSection.containsKey(SyntaxKissDyftv4.fields) || !(parsedSection.get(SyntaxKissDyftv4.fields) instanceof Map))
                            throw new InvalidSchemaException("Invalid section ".concat(sectionName).concat(" for schema ").concat(name));
                        Map<String, Object> parsedSectionFields = (Map<String, Object>) parsedSection.get(SyntaxKissDyftv4.fields);
                        Map<String,Object> parentSectionFields = (Map)section.get(SyntaxKissDyftv4.fields);
                        parentSectionFields.putAll(parsedSectionFields);
                    }
                }
            }
        }else{
            sections = parsedSections;
        }
        schema = new Schema(dFields, sections, metadata);
        schemas.put(schema.getMetadata().getName(), schema);
        return schema;
    }

    public Schema getSchema(String name){
        return schemas.get(name);
    }

    public void setSchemaLoader(SchemaLoader schemaLoader){
        this.schemaLoader = schemaLoader;
    }

    public void setTypeValidationVisitor(String type, TypeValidationVisitor visitor){
        Factory.getInstance().getSchemaValidator().setTypedValidator(type,visitor);
    }

}
