package madJesters.schematics.validation.type;

import madJesters.schematics.InvalidSchemaException;
import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class StringVisitor implements TypeValidationVisitor {

    protected Map<String,Class> syntax;

    public StringVisitor(Map<String,Class> globalSyntax){
        syntax = new HashMap<>();
        syntax.putAll(globalSyntax);
        syntax.put(SyntaxKissDyftv4.maxLength,Integer.class);
        syntax.put(SyntaxKissDyftv4.type,String.class);
        syntax.put(SyntaxKissDyftv4.regex,String.class);
        syntax.put(SyntaxKissDyftv4.enuma, List.class);
    }

    @Override
    public void visit(String fieldName, Object value,Map<String,Object> schemaSyntax) throws ValidationException {

        if(!(value instanceof String)){
            throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
        }

        int maxLength = 250;
        if(schemaSyntax.containsKey(SyntaxKissDyftv4.maxLength)){
            maxLength =(Integer)schemaSyntax.get(SyntaxKissDyftv4.maxLength);
        }

        if(((String)value).length() > maxLength ){
            throw new ValidationException(String.join(" ","Invalid value" , (String)value , "Exceeds max length", String.valueOf(maxLength )));
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.regex)){
            Pattern pattern = Pattern.compile((String)schemaSyntax.get(SyntaxKissDyftv4.regex));
            if(!pattern.matcher((String)value).matches())
                throw new ValidationException(("Invalid value : value ".concat((String)value).concat(" does not match regex ")));
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.enuma)){
            List<String> enuma = (List)schemaSyntax.get(SyntaxKissDyftv4.enuma);
            if(!enuma.contains((String)value)){
                throw new ValidationException(String.join(" ","Invalid value" , (String)value , "not in enum list"));
            }
        }
    }

    @Override
    public void validateSyntax(String fieldName, Map<String, Object> schemaSyntax) throws InvalidSchemaException{
        Iterator<String> iterator =schemaSyntax.keySet().iterator();
        while(iterator.hasNext()){
            String key = iterator.next();
            if(!syntax.containsKey(key)){
              throw new InvalidSchemaException(String.join( " ",fieldName, ": Invalid key",key));
            }

            if (!syntax.get(key).isInstance(schemaSyntax.get(key))) {
                throw new InvalidSchemaException(String.join(" ",fieldName, " : Invalid value for key ", key));
            }

            if(key.equals(SyntaxKissDyftv4.enuma)){
                List enuma = (List)schemaSyntax.get(key);
                for(Object val:enuma){
                    if(!(val instanceof String)){
                        throw new InvalidSchemaException(String.join(" ",fieldName, " : Invalid value for key ", key));
                    }
                }
            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.regex)){
            try {
                Pattern pattern = Pattern.compile((String)schemaSyntax.get(SyntaxKissDyftv4.regex));
            }catch(PatternSyntaxException e){
                throw new InvalidSchemaException("Invalid regex ".concat((String)schemaSyntax.get(SyntaxKissDyftv4.regex)).concat(" on field name ".concat(fieldName)));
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
