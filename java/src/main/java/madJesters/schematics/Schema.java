package madJesters.schematics;

import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class Schema {

    //loosely based on draft-zyp-json-schema-04
    private Map<String,Object> fields;
    private Map<String, Object> sections;
    private Map<String,Object> defaultFields;
    private Map<String,Object> sectionReadACLs;
    private Map<String,Object> sectionWriteACLs;
    private Map<String,String> fieldSection;
    private Metadata metadata;
    private SchemaValidator schemaValidator = Factory.getInstance().getSchemaValidator();

    public Schema(Map<String,Object> defaultFields,Map<String,Object> sections, Metadata metadata) throws InvalidSchemaException {
        this. metadata = metadata;
        this.fields = new HashMap<>();
        this.sections = new HashMap<>();
        this.fieldSection = new HashMap<>();
        this.sectionReadACLs = new HashMap<>();
        this.sectionWriteACLs  = new HashMap<>();

        schemaValidator.validateSchemaSyntax(defaultFields,sections);
        if(defaultFields != null){
            this.defaultFields = new HashMap<>();
            this.fields.putAll(this.defaultFields);
        }

        if(sections != null) {
            this.sections = sections;
            for (String sectionName : sections.keySet()) {
                Map<String, Object> section = (Map<String, Object>) sections.get(sectionName);
                Map<String, Object> fields = (Map<String, Object>) section.get(SyntaxKissDyftv4.fields);
                if(section.containsKey(SyntaxKissDyftv4.readACL)){
                    sectionReadACLs.put(sectionName,section.get(SyntaxKissDyftv4.readACL));
                }
                if(section.containsKey(SyntaxKissDyftv4.writeACL)){
                    sectionWriteACLs.put(sectionName,section.get(SyntaxKissDyftv4.writeACL));
                }

                for(String fieldName: fields.keySet()){
                    fieldSection.put(fieldName,sectionName);
                }
                this.fields.putAll(fields);
            }
        }
    }

    public void validate(Map<String,Object> data, boolean isUpdate) throws ValidationException{
        schemaValidator.validateSchema(data, fields,isUpdate);
    }

    public Metadata getMetadata(){
        return metadata;
    }

    public Map<String,Object> getDefaultFields(){
        return this.defaultFields;
    }

    public Map<String,Object> getSections(){
        return this.sections;
    }

    public String getFieldType(String fieldName){
        Map<String,Object> field = (Map) fields.get(fieldName);
        String type =  (String)field.get(SyntaxKissDyftv4.type);
        return type;
    }

    public String getArrayFieldType(String fieldName){
        Map<String,Object> field = (Map) fields.get(fieldName);
        Map<String,Object> items =(Map)field.get(SyntaxKissDyftv4.items);
        String  type = (String)items.get(SyntaxKissDyftv4.type);
        return type;
    }

    public boolean fieldHasEnum(String fieldName){
        Map<String,Object> field = (Map) fields.get(fieldName);
        String  type = (String) field.get(SyntaxKissDyftv4.type);
        if(type.equals(SyntaxKissDyftv4.typeArray)){
            Map<String,Object> items =(Map)field.get(SyntaxKissDyftv4.items);
            return items.containsKey(SyntaxKissDyftv4.enuma);
        }else{
            return field.containsKey(SyntaxKissDyftv4.enuma);
        }
    }

    public boolean isSectionReadAllowed(String sectionName,String username,List groups,String owner) throws InvalidSchemaException {
        Object acl;// can be a List or a String javascript vibes
        if(sectionReadACLs.containsKey(sectionName)){
             acl = sectionReadACLs.get(sectionName);
        }else{
            acl = metadata.getReadACL();
        }
        return schemaValidator.isUserAllowed(acl, username,groups,owner);
    }

    public boolean isFieldReadAllowed(String fieldName, String username,List groups,String owner) throws InvalidSchemaException{
        String sectionName = null;
        if(fieldSection.containsKey(fieldName)){
            sectionName = fieldSection.get(fieldName);
            return isSectionReadAllowed(sectionName,username,groups,owner);
        }
        return schemaValidator.isUserAllowed(metadata.getReadACL(), username,groups,owner);
    }

    public boolean isEntityReadAllowed(String username,List groups, String owner) throws InvalidSchemaException {
        if(defaultFields != null && defaultFields.size() > 0 ){ ///if there are default fields and the user is allowed with the default schema acls then user is allowed access to parts  of this entity
            boolean isAllowed = schemaValidator.isUserAllowed(metadata.getReadACL(),username,groups,owner);
            if(isAllowed){
                return true;
            }
        }
        for(String sectionName:sections.keySet()){
            if(isSectionReadAllowed(sectionName,username,groups,owner)){
                return true;
            }
        }
        return false;
    }

    public boolean isSectionWriteAllowed(String sectionName,String username, List groups,String owner) throws InvalidSchemaException{
        Object acl;// can be a List or a String javascript vibes
        if(sectionWriteACLs.containsKey(sectionName)){
            acl = sectionWriteACLs.get(sectionName);
        }else{
            acl = metadata.getWriteACL();
        }
        return schemaValidator.isUserAllowed(acl, username,groups,owner);
    }

    public boolean isFieldWriteAllowed(String fieldName,String username,List groups, String owner) throws InvalidSchemaException{
        String sectionName = null;
        if(fieldSection.containsKey(fieldName)){
            sectionName = fieldSection.get(fieldName);
            return isSectionWriteAllowed(sectionName,username,groups,owner);
        }
        return schemaValidator.isUserAllowed(metadata.getWriteACL(), username,groups,owner);
    }

    public boolean isEntityWriteAllowed(String username,List groups, String owner) throws InvalidSchemaException {
        if(defaultFields != null && defaultFields.size() > 0 ){ ///if there are default fields and the user is allowed with the default schema acls then user is allowed access to parts  of this entity
            boolean isAllowed = schemaValidator.isUserAllowed(metadata.getWriteACL(),username,groups,owner);
            if(isAllowed){
                return true;
            }
        }
        for(String sectionName:sections.keySet()){
            if(isSectionWriteAllowed(sectionName,username,groups,owner)){
                return true;
            }
        }
        return false;
    }
}
