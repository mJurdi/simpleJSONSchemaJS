package madJesters.schematics.validation.global;

import madJesters.schematics.ValidationException;
import madJesters.schematics.syntax.SyntaxKissDyftv4;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class OnCreationVisitor implements GlobalValidationVisitor {

    @Override
    public Map<String, Class> getSyntax() {
        Map<String,Class> syntax = new HashMap<>();
        syntax.put(SyntaxKissDyftv4.onCreation,Boolean.class);
        syntax.put(SyntaxKissDyftv4.locked,Boolean.class);
        return syntax;
    }

    @Override
    public void visit(String fieldName, Map<String, Object> data, Map<String, Object> schema,boolean isUpdate) throws ValidationException {

        if(schema.containsKey(SyntaxKissDyftv4.onCreation)) {
            boolean fieldExists = data.containsKey(fieldName);
            if (fieldExists) {
                if (schema.get(SyntaxKissDyftv4.type).equals(SyntaxKissDyftv4.typeString)) {
                    if (data.get(fieldName) instanceof String)
                        fieldExists = data.get(fieldName) != null && !((String) data.get(fieldName)).trim().equals("");
                }
                if (schema.get(SyntaxKissDyftv4.type).equals(SyntaxKissDyftv4.typeArray)) {
                    if (data.get(fieldName) instanceof List)
                        fieldExists = data.get(fieldName) != null && (((List) data.get(fieldName)).size() > 0);
                }
            }

            if (schema.containsKey(SyntaxKissDyftv4.locked) && (Boolean) schema.get(SyntaxKissDyftv4.locked)){
                if (fieldExists && isUpdate) {
                    throw new ValidationException(" OnCreation is active, attempted at updating field ".concat(fieldName));
                }
            }

            if (!isUpdate && !fieldExists) {
                throw new ValidationException(" OnCreation is active, field not being instantiated ".concat(fieldName));
            }
        }
    }
}