package madJesters.schematics.validation.type;

import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.math.BigDecimal;
import java.util.Map;

public class NumericRangeVisitor extends NumericVisitor implements TypeValidationVisitor {

    public NumericRangeVisitor(Map<String,Class> globalSyntax){
        super(globalSyntax);
        syntax.remove(SyntaxKissDyftv4.enuma);//maybe we should have done it the other way around but moving on
    }

    @Override
    public void visit(String fieldName, Object value, Map<String, Object> schemaSyntax) throws ValidationException {
        if(!(value instanceof Map)){
            throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
        }
        Map<String,Object> minMaxMap = (Map) value;
        if(!minMaxMap.containsKey(SyntaxKissDyftv4.min) && !minMaxMap.containsKey(SyntaxKissDyftv4.max)){
            throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
        }

        BigDecimal rangeMin = new BigDecimal(String.valueOf(minMaxMap.get(SyntaxKissDyftv4.min)));
        BigDecimal rangeMax = new BigDecimal(String.valueOf(minMaxMap.get(SyntaxKissDyftv4.max)));

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)){
            if(schemaSyntax.get(SyntaxKissDyftv4.decimal).equals("float")) {
                if (rangeMin.floatValue() == Float.POSITIVE_INFINITY || rangeMin.floatValue() == Float.NEGATIVE_INFINITY){
                    throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
                }
                if (rangeMax.floatValue() == Float.POSITIVE_INFINITY || rangeMax.floatValue() == Float.NEGATIVE_INFINITY){
                    throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
                }
            }else{
                if (rangeMin.doubleValue() == Double.POSITIVE_INFINITY || rangeMin.doubleValue() == Double.NEGATIVE_INFINITY){
                    throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
                }
                if (rangeMax.doubleValue() == Double.POSITIVE_INFINITY || rangeMax.doubleValue() == Double.NEGATIVE_INFINITY){
                    throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
                }
            }
        }else{
            if(!(minMaxMap.get(SyntaxKissDyftv4.min) instanceof Integer) || !(minMaxMap.get(SyntaxKissDyftv4.max) instanceof Integer)){
                throw new ValidationException(String.join(" ","Invalid value",String.valueOf(value),"for field", fieldName));
            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.min)){
            BigDecimal min = new BigDecimal(String.valueOf(schemaSyntax.get(SyntaxKissDyftv4.min)));
            if(!schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)){
                if( rangeMin.intValue() < min.intValue() || rangeMax.intValue() < min.intValue()){
                    throw new ValidationException( String.join(" ",String.valueOf(value),"is less than" ,String.valueOf(min)));
                }
            }else{
                if(schemaSyntax.get(SyntaxKissDyftv4.decimal).equals("float")){
                    if( rangeMin.floatValue() < min.floatValue() || rangeMax.floatValue() < min.floatValue()){
                        throw new ValidationException( String.join(" ",String.valueOf(value),"is less than" ,String.valueOf(min)));
                    }
                }else{
                    if( rangeMin.doubleValue() < min.doubleValue() || rangeMax.doubleValue() < min.doubleValue()){
                        throw new ValidationException( String.join(" ",String.valueOf(value),"is less than" ,String.valueOf(min)));
                    }
                }

            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.max)){
            BigDecimal max = new BigDecimal(String.valueOf(schemaSyntax.get(SyntaxKissDyftv4.max)));
            if(!schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)){
                if( rangeMin.intValue() > max.intValue() || rangeMax.intValue() > max.intValue()){
                    throw new ValidationException( String.join(" ",String.valueOf(value),"is higher than" ,max.toString()));
                }
            }else{
                if(schemaSyntax.get(SyntaxKissDyftv4.decimal).equals("float")){
                    if( rangeMin.floatValue() > max.floatValue() || rangeMax.floatValue() > max.floatValue()){
                        throw new ValidationException( String.join(" ",String.valueOf(value),"is higher than" ,max.toString()));
                    }
                }else{
                    if( rangeMin.doubleValue() > max.doubleValue() || rangeMax.doubleValue() > max.doubleValue()){
                        throw new ValidationException( String.join(" ",String.valueOf(value),"is higher than" ,max.toString()));
                    }
                }
            }
        }

        if(schemaSyntax.containsKey(SyntaxKissDyftv4.decimal)){
            if(schemaSyntax.get(SyntaxKissDyftv4.decimal).equals("float")){
                if (rangeMin.floatValue() >= rangeMax.floatValue()) {
                    throw new ValidationException(String.join(" ", "Invalid value", String.valueOf(value), "for field", fieldName));
                }
            }else{
                if (rangeMin.doubleValue() >= rangeMax.doubleValue()) {
                    throw new ValidationException(String.join(" ", "Invalid value", String.valueOf(value), "for field", fieldName));
                }
            }
        }else {
            if (rangeMin.intValue() >= rangeMax.intValue()) {
                throw new ValidationException(String.join(" ", "Invalid value", String.valueOf(value), "for field", fieldName));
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
