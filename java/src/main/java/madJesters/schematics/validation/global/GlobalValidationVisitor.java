package madJesters.schematics.validation.global;

import madJesters.schematics.ValidationException;

import java.util.Map;

public interface GlobalValidationVisitor {

    public Map<String,Class> getSyntax();

    public void visit(String fieldName, Map<String,Object> data, Map<String,Object> fieldSchema,boolean isUpdate) throws ValidationException;
}
