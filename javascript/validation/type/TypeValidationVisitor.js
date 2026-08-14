import {InvalidSchemaError} from '../../errors/InvalidSchemaError.js';
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';
import {Factory} from "../../Factory.js"

//abstract class do not use this class for anything other than extending it
export class TypeValidationVisitor{
	_fieldSchemaDefinition = {}
	
	constructor(){
		this._fieldSchemaDefinition[Syntax.type] = "string"	
	}
	
	visit(fieldName, value , schemaFieldDef){
	}
	
	addGlobalValidationDefFields(schemaDefinitions){
		Object.assign(this._fieldSchemaDefinition,schemaDefinitions)
	}
	
	validateSyntax(fieldName,schemaFieldDef){
		for (const [key, value] of Object.entries(schemaFieldDef)) {
			
			if(this._fieldSchemaDefinition[key] == null){
				throw new InvalidSchemaError("Invalid Schema Def field " + fieldName)
			}
		
			//validate the type of the value of the key
			if(this._fieldSchemaDefinition[key] == "array"){
				if(typeof value == "object"){
					if(!Array.isArray(value)){
						throw new InvalidSchemaError("Invalid Schema value type for field " + fieldName + " from key " + key); 
					}
				}else{
					throw new InvalidSchemaError("Invalid Schema value type for field " + fieldName + " from key " + key); 
				}
			}else{
				if(typeof value != this._fieldSchemaDefinition[key]){
					throw new InvalidSchemaError("Invalid Schema value type for field " + fieldName + " from key " + key); 
				}
			}
		}
	}
}
