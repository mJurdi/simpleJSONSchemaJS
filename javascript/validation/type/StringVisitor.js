import {TypeValidationVisitor} from './TypeValidationVisitor.js';
import {InvalidSchemaError} from '../../errors/InvalidSchemaError.js';
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';

export class StringVisitor extends TypeValidationVisitor{
	
	constructor(){
		super()
		this._fieldSchemaDefinition[Syntax.maxLength] = "string"
		this._fieldSchemaDefinition[Syntax.enuma] = "array"	
		this._fieldSchemaDefinition[Syntax.regex] = "string"	
	}
	
	visit(fieldName, value , schemaFieldDef){
		if(typeof value != "string"){
			throw new InvalidValueError("validation-invalidValueType", fieldName,value);
		}
				
		const maxLength = schemaFieldDef[Syntax.maxLength] || 250;
		if(value.length > maxLength){
			throw new InvalidValueError("validation-maxLength", fieldName,value);
		}	
		
		if(schemaFieldDef[Syntax.regex]){
			var regex = new RegExp(schemaFieldDef[Syntax.regex])
			if(!regex.test(value)){
				throw new InvalidValueError("validation-invalidValue",fieldName,value);
			}
		}
		
		if(schemaFieldDef[Syntax.enuma]){
			if(!schemaFieldDef[Syntax.enuma].includes(value)){
				throw new InvalidValueError("validation-notInOption", fieldName,value);
			}	
		}
	}
	
	validateSyntax(fieldName,schemaFieldDef){
		super.validateSyntax(fieldName,schemaFieldDef)
		
		if(schemaFieldDef[Syntax.regex]){
			try{
				const regex = new RegExp(schemaFieldDef[Syntax.regex])
				
			}catch(e){
				if(e instanceof SyntaxError){
					throw new InvalidSchemaError("Invalid Regex ".concat(schemaFieldDef[Syntax.regex]))
				}
			}
		}
		
		if(schemaFieldDef[Syntax.enuma]){
			for(var val in schemaFieldDef[Syntax.enuma]){
				if(typeof val != "string"){
					throw new InvalidSchemaError("Invalid enum value for field ${fieldName}");
				}	
			}
		}
	}
	
}
