package madJesters.schematics.validation.global;

import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.HashMap;
import java.util.Map;

public class RequiredVisitor implements GlobalValidationVisitor {
    @Override
    public Map<String, Class> getSyntax() {
        Map<String,Class> syntax = new HashMap<>();
        syntax.put(SyntaxKissDyftv4.required,Boolean.class);
        return syntax;
    }

    @Override
    public void visit(String fieldName, Map<String, Object> data, Map<String, Object> fieldSchema, boolean isUpdate) throws ValidationException {
        if(fieldSchema.containsKey(SyntaxKissDyftv4.required)){
            if(!data.containsKey(fieldName)){
                throw new ValidationException(String.join(" ", "field" ,fieldName,"is required and not being passed"));
            }
        }
    }
}
