package madJesters.schematics;

import madJesters.schematics.syntax.SyntaxKissDyftv4;
import madJesters.schematics.validation.ACLVisitor;
import madJesters.schematics.validation.global.GlobalValidationVisitor;
import madJesters.schematics.validation.global.OnCreationVisitor;
import madJesters.schematics.validation.global.RequiredVisitor;
import madJesters.schematics.validation.type.*;

import java.util.*;


public class SchemaValidator {

    private Map<String, TypeValidationVisitor> typedValidationVisitors;
    private Map<String, GlobalValidationVisitor> globalValidationVisitor;
    private ACLVisitor aclVisitor;


    public SchemaValidator() {
        globalValidationVisitor= new HashMap<>();
        Map<String,Class>    globalSyntax = new HashMap<>();
        GlobalValidationVisitor onCreationVisitor = new OnCreationVisitor();
        globalSyntax.putAll(onCreationVisitor.getSyntax());
        globalValidationVisitor.put(SyntaxKissDyftv4.onCreation, onCreationVisitor);
        GlobalValidationVisitor requiredVisitor = new RequiredVisitor();
        globalSyntax.putAll(requiredVisitor.getSyntax());
        globalValidationVisitor.put(SyntaxKissDyftv4.required, requiredVisitor);

        typedValidationVisitors = new HashMap<>();
        typedValidationVisitors.put(SyntaxKissDyftv4.typeArray,new ArrayVisitor(globalSyntax));
        typedValidationVisitors.put(SyntaxKissDyftv4.typeInteger, new NumericVisitor(globalSyntax));
        typedValidationVisitors.put(SyntaxKissDyftv4.typeString, new StringVisitor(globalSyntax));
        typedValidationVisitors.put(SyntaxKissDyftv4.typeIntegerRange, new NumericRangeVisitor(globalSyntax));


        aclVisitor = new ACLVisitor();
    }

    public void validateSchemaSyntax(Map<String,Object> defaultFields,Map<String,Object> sections) throws InvalidSchemaException {
        if(defaultFields == null && sections == null){
            throw new InvalidSchemaException("Schema has no fields");
        }
        if(defaultFields != null)
            validateFieldsSyntax(defaultFields);
        if(sections != null) {
            for (String sectionName : sections.keySet()) {
                if(!(sections.get(sectionName) instanceof Map) ){
                    throw new InvalidSchemaException("Invalid Schema section ".concat(sectionName));
                }
                Map<String,Object> section = (Map<String,Object>)sections.get(sectionName);
                if(section.containsKey(SyntaxKissDyftv4.readACL)){
                    aclVisitor.validateSyntax(section.get(SyntaxKissDyftv4.readACL));
                }
                if(section.containsKey(SyntaxKissDyftv4.writeACL)){
                    aclVisitor.validateSyntax(section.get(SyntaxKissDyftv4.writeACL));
                }

                if(!section.containsKey(SyntaxKissDyftv4.fields)){
                    throw new InvalidSchemaException("Invalid Schema section ".concat(sectionName).concat( ": Schema has no fields "));
                }
                if(!(section.get(SyntaxKissDyftv4.fields) instanceof Map)){
                    throw new InvalidSchemaException("Invalid Schema section ".concat(sectionName).concat( ": Schema has invalid fields "));
                }
                validateFieldsSyntax((Map<String,Object>)section.get(SyntaxKissDyftv4.fields));
            }
        }
    }

    private void validateFieldsSyntax(Map<String,Object> fields) throws InvalidSchemaException{
        Iterator<String> fieldNames = fields.keySet().iterator();
        while(fieldNames.hasNext()){
            String fieldName = fieldNames.next();
            Map<String,Object> fieldProperties =(Map)fields.get(fieldName);
            String type = (String)fieldProperties.get(SyntaxKissDyftv4.type);
            validateType(type);
            TypeValidationVisitor visitor = getTypedVisitor(type);
            visitor.validateSyntax(fieldName,fieldProperties);
        }

    }


    public void validateSchema(Map<String,Object> properties,Map<String,Object> schemaSyntax, boolean isUpdate) throws ValidationException {
        List<GlobalValidationVisitor> globalValidators = new ArrayList<GlobalValidationVisitor>();
        globalValidators.addAll(globalValidationVisitor.values());

        Iterator<String> fields = schemaSyntax.keySet().iterator();
        while(fields.hasNext()) {
            String field = fields.next();
            Map<String, Object> fieldSchema = (Map) schemaSyntax.get(field);
            for(GlobalValidationVisitor globalVisitor:globalValidators){
                globalVisitor.visit(field,properties,fieldSchema,isUpdate);
            }
        }

        Iterator<String> fieldNames = properties.keySet().iterator();
        while(fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            Object val =  properties.get(fieldName);
            if(!schemaSyntax.containsKey(fieldName)){
                throw new ValidationException(String.join(" ","Invalid field ",fieldName));
            }

            Map<String, Object> fieldSchema = (Map) schemaSyntax.get(fieldName);
            String type = (String) fieldSchema.get(SyntaxKissDyftv4.type);
            TypeValidationVisitor visitor = getTypedVisitor(type);
            visitor.visit(fieldName,val,fieldSchema);
        }
    }

    public TypeValidationVisitor getTypedVisitor(String type){
        return typedValidationVisitors.get(type);
    }

    public void validateType(String type) throws InvalidSchemaException{
        if(!typedValidationVisitors.containsKey(type)){
            throw new InvalidSchemaException(String.join("Invalid type ",type));
        }
    }

    public void setTypedValidator(String type, TypeValidationVisitor visitor){
        typedValidationVisitors.put(type,visitor);
    }

    public void setGlobalValidationVisitor(String attribute,GlobalValidationVisitor visitor){
        if(globalValidationVisitor.containsKey(attribute)){
            for(String typeKey : typedValidationVisitors.keySet()){
                typedValidationVisitors.get(typeKey).removeGlobalSyntax(globalValidationVisitor.get(attribute).getSyntax());
                typedValidationVisitors.get(typeKey).addGlobalSyntax(visitor.getSyntax());
            }
        }else{
            for(String typeKey : typedValidationVisitors.keySet()){
                typedValidationVisitors.get(typeKey).addGlobalSyntax(visitor.getSyntax());
            }
        }
        globalValidationVisitor.put(attribute,visitor);
    }

    public void setAclVisitor(ACLVisitor aclVisitor){
        this.aclVisitor = aclVisitor;
    }

    public ACLVisitor getAclVisitor(){
        return this.aclVisitor;
    }

    public boolean isUserAllowed(Object acl, String username,List groups,String owner) throws InvalidSchemaException {
        return aclVisitor.visit(acl,username,groups,owner);
    }

}
