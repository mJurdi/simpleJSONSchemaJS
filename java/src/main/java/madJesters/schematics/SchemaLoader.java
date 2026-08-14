package madJesters.schematics;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;

public class SchemaLoader {


    public Map<String,Object> loadSchema(String basePath,String name ) throws FileNotFoundException,InvalidSchemaException {
        ObjectMapper mapper = new ObjectMapper();
        String fullPath = basePath.concat(name).concat(".json");
        File from = new File(fullPath);
        TypeReference<HashMap<String,Object>> typeRef
                = new TypeReference<HashMap<String,Object>>() {};
        try {
            HashMap<String, Object> o = mapper.readValue(from, typeRef);
            return o;
        }catch(Exception e){
            throw new InvalidSchemaException("Invalid Schema, cannot parse json");
        }
    }
}
