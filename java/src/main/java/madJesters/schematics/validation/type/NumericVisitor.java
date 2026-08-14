package madJesters.schematics.validation.type;

import madJesters.schematics.InvalidSchemaException;
import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class NumericVisitor implements TypeValidationVisitor {
    protected Map<String,Class> syntax;

    public NumericVisitor(Map<String,Class> globalSyntax) {
        syntax = new HashMap<>();
        syntax.putAll(globalSyntax);
        syntax.put(SyntaxKissDyftv4.min, Integer.class);
        syntax.put(SyntaxKissDyftv4.max, Integer.class);
        syntax.put(SyntaxKissDyftv4.type, String.class);
        syntax.put(SyntaxKissDyftv4.enuma, List.class);
        syntax.put(SyntaxKissDyftv4.decimal,String.class);
    }

    @Override
    public void visit(String fieldName, Object value,Map<String,Object> schemaSyntax) throws ValidationException {
        BigDecimal bgValue = new BigDecimal(String.valueOf(value));
        if(!schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)){
            if(!(value instanceof Integer)){
                throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
            }
        }else {
            //using BigDecimal as we don't know how the various parsers will parse the values, if they will use precision or not or will always parse as Double
            BigDecimal bg = new BigDecimal(String.valueOf(value));
            if(schemaSyntax.get(SyntaxKissDyftv4.decimal).equals("float")) {
                if(bg.floatValue() == Float.POSITIVE_INFINITY ||bg.floatValue() == Float.NEGATIVE_INFINITY ){
                    throw new ValidationException("Invalid Value ".concat(String.valueOf(value)).concat(" for field ").concat(fieldName));
                }
            }else{
                if(bg.doubleValue() == Double.POSITIVE_INFINITY ||bg.doubleValue() == Double.NEGATIVE_INFINITY ){
                    throw new ValidationException("Invalid Value ".concat(String.valueOf(value)).concat(" for field ").concat(fieldName));
                }
            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.min)){
            if(!schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)) {
                int min = (int) schemaSyntax.get(SyntaxKissDyftv4.min);
                if (((int) value) < min) {
                    throw new ValidationException(String.join(" ", String.valueOf(value), "is less than", String.valueOf(min)));
                }
            }else{
                BigDecimal bgMin = new BigDecimal(String.valueOf(schemaSyntax.get(SyntaxKissDyftv4.min)));
                switch((String)schemaSyntax.get(SyntaxKissDyftv4.decimal)){
                    case "float":{
                        if(bgValue.floatValue() < bgMin.floatValue()){
                            throw new ValidationException("Invalid Value , value ".concat(String.valueOf(value)).concat(" is Lower than ".concat(bgMin.toString())));
                        }
                    }
                    case "double":{
                        if(bgValue.doubleValue() < bgMin.doubleValue()){
                            throw new ValidationException("Invalid Value , value ".concat(String.valueOf(value)).concat(" is Lower than ".concat(bgMin.toString())));
                        }
                    }
                }

            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.max)){
            if(!schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)) {
                int max = (int) schemaSyntax.get(SyntaxKissDyftv4.max);
                if ((int) value > max) {
                    throw new ValidationException(String.join(" ", "Invalid value for fieldName", fieldName, ":", String.valueOf(value), " is more than ", String.valueOf(max)));
                }
            }else{
                BigDecimal bgMax = new BigDecimal(String.valueOf(schemaSyntax.get(SyntaxKissDyftv4.max)));
                switch((String)schemaSyntax.get(SyntaxKissDyftv4.decimal)){
                    case "float":{
                        if(bgValue.floatValue() > bgMax.floatValue()){
                            throw new ValidationException("Invalid Value , value ".concat(String.valueOf(value)).concat(" is higher than ".concat(bgMax.toString())));
                        }
                    }
                    case "double":{
                        if(bgValue.doubleValue() > bgMax.doubleValue()){
                            throw new ValidationException("Invalid Value , value ".concat(String.valueOf(value)).concat(" is higher than ".concat(bgMax.toString())));
                        }
                    }
                }
            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.enuma)){
            List<String> enuma = (List)schemaSyntax.get(SyntaxKissDyftv4.enuma);
            if(!enuma.contains((Integer)value)){
                throw new ValidationException(String.join(" ","Invalid value" , String.valueOf(value) , "not in enum list"));
            }
        }

    }

    @Override
    public void validateSyntax(String fieldName, Map<String, Object> schemaSyntax) throws InvalidSchemaException {
        Iterator<String> iterator =schemaSyntax.keySet().iterator();

        while(iterator.hasNext()){
            String key = iterator.next();
            if(!syntax.containsKey(key)){
                throw new InvalidSchemaException(String.join(" ","Invalid key",key));
            }
            if(syntax.equals(SyntaxKissDyftv4.decimal) && !(syntax.equals("double") || syntax.equals("float"))){
                throw new InvalidSchemaException("Invalid value for decimal");
            }

            if((key.equals(SyntaxKissDyftv4.min) || key.equals(SyntaxKissDyftv4.max)) && syntax.containsKey(SyntaxKissDyftv4.decimal)){ //default to integer
                BigDecimal bgVal = new BigDecimal(String.valueOf(schemaSyntax.get(key)));
                if(syntax.get(SyntaxKissDyftv4.decimal).equals("float")){
                    if(bgVal.floatValue() == Float.POSITIVE_INFINITY ||bgVal.floatValue() == Float.NEGATIVE_INFINITY ){
                        throw new InvalidSchemaException(String.join(" ", "Invalid value for key ", key));
                    }
                }else{
                    if(bgVal.doubleValue() == Double.POSITIVE_INFINITY || bgVal.doubleValue() == Double.NEGATIVE_INFINITY ){
                        throw new InvalidSchemaException(String.join(" ", "Invalid value for key ", key));
                    }
                }
            }else {
                if (!syntax.get(key).isInstance(schemaSyntax.get(key))) {
                    throw new InvalidSchemaException(String.join(" ", "Invalid value for key ", key));
                }
            }

            if(key.equals(SyntaxKissDyftv4.enuma)){
                List enuma = (List)schemaSyntax.get(key);
                for(Object val:enuma){
                    if(!(val instanceof Integer)){
                        throw new InvalidSchemaException(String.join(" ",fieldName, " : Invalid value for key ", key));
                    }
                }
            }

        };
    }

    @Override
    public void addGlobalSyntax(Map<String, Class> globalSyntax) {
        this.syntax.putAll(globalSyntax);
    }

    @Override
    public void removeGlobalSyntax(Map<String, Class> globalSyntax) {
        for(String key : globalSyntax.keySet())
            this.syntax.remove(key);
    }


}
