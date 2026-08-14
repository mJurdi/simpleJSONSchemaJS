package madJesters.schematics.validation.type;

import madJesters.schematics.Factory;
import madJesters.schematics.InvalidSchemaException;
import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.*;

public class ArrayVisitor implements TypeValidationVisitor {

    protected Map<String,Class> syntax;

    public ArrayVisitor(Map<String,Class> globalSyntax){
        syntax = new HashMap<>();
        syntax.putAll(globalSyntax);
        syntax.put(SyntaxKissDyftv4.items, Map.class);
        syntax.put(SyntaxKissDyftv4.maxItems,Integer.class);
        syntax.put(SyntaxKissDyftv4.type,String.class);
        syntax.put(SyntaxKissDyftv4.uniqueItems,Boolean.class);
    }

    @Override
    public void visit(String fieldName, Object value,Map<String,Object> schemaSyntax) throws ValidationException {
        if(!(value instanceof List)){
            throw new ValidationException(String.join( " ","Invalid value", String.valueOf(value) , "for fieldName", fieldName ));
        }

        TypeValidationVisitor visitor;
        Map<String,Object> itemSchema;

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.items)){
            itemSchema = (Map<String,Object>)schemaSyntax.get(SyntaxKissDyftv4.items);
            visitor = Factory.getInstance().getSchemaValidator().getTypedVisitor((String) itemSchema.get(SyntaxKissDyftv4.type));
        }else{
            itemSchema = new HashMap<>();
            itemSchema.put(SyntaxKissDyftv4.type, SyntaxKissDyftv4.typeString);
            visitor = Factory.getInstance().getSchemaValidator().getTypedVisitor(SyntaxKissDyftv4.typeString);
        }

        List valueList= (List)value;
        HashSet<Object> uniqueSet = null;
        boolean isUniqueItems =schemaSyntax.containsKey(SyntaxKissDyftv4.uniqueItems) && (Boolean)schemaSyntax.get(SyntaxKissDyftv4.uniqueItems);
        if(isUniqueItems)
            uniqueSet = new HashSet<Object>();

        for(Object val : valueList){
            if(isUniqueItems) {
                if (uniqueSet != null && uniqueSet.contains(val)) {
                    throw new ValidationException(String.join(" ","Val", String.valueOf(value), "not unique for fieldName", fieldName));
                }
                uniqueSet.add(val);
            }
            visitor.visit(fieldName,val,itemSchema);
        }
    }

    @Override
    public void validateSyntax(String fieldName, Map<String, Object> schemaSyntax) throws InvalidSchemaException {
        Iterator<String> iterator =schemaSyntax.keySet().iterator();
        while(iterator.hasNext()) {
            String key = iterator.next();
            if (!syntax.containsKey(key)) {
                throw new InvalidSchemaException(String.join(" ", "Invalid key", key, "for fieldName", fieldName));
            }

            if (!syntax.get(key).isInstance(schemaSyntax.get(key))) {
                throw new InvalidSchemaException(String.join(" ", "Invalid value for key", key, "for fieldName", fieldName));
            }
        }
    }

    @Override
    public void addGlobalSyntax(Map<String, Class> globalSyntax) {
        this.syntax.putAll(globalSyntax);
    }

    @Override
    public void removeGlobalSyntax(Map<String, Class> globalSyntax) {
        for(String key:globalSyntax.keySet())
            this.syntax.remove(key);
    }
}
