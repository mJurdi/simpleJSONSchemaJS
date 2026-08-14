package madJesters.schematics.validation.type;

import madJesters.schematics.InvalidSchemaException;
import madJesters.schematics.ValidationException;

import java.util.Map;

public interface TypeValidationVisitor {

    public void visit(String fieldName, Object entry, Map<String,Object> schemaSyntax) throws  ValidationException;

    public void validateSyntax(String fieldName, Map<String,Object> schemaSyntax) throws InvalidSchemaException;

    public void addGlobalSyntax(Map<String,Class> globalSyntax);

    public void removeGlobalSyntax(Map<String,Class> globalSyntax);


}
