import {TypeValidationVisitor} from "./TypeValidationVisitor.js";
import {InvalidSchemaError} from "../../errors/InvalidSchemaError.js";
import {InvalidValueError} from "../../errors/InvalidValueError.js";
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';

export class NumericVisitor extends TypeValidationVisitor{
	
	constructor(){
		super()
		this._fieldSchemaDefinition[Syntax.min] = "number"
		this._fieldSchemaDefinition[Syntax.max] = "number"
		this._fieldSchemaDefinition[Syntax.enuma] = "array"
		this._fieldSchemaDefinition[Syntax.decimal] = "string"
	}
	
	visit(fieldName, value , schemaFieldDef){
		
		if(schemaFieldDef[Syntax.decimal]){
			if(schemaFieldDef[Syntax.decimal] == "float"){
				var parsedVal = parseFloat(value)
				if(Number.isNaN(parsedVal)){
					throw new InvalidValueError("validation-invalidValueType", fieldName,value)
				}	
			}else if(schemaFieldDef[Syntax.decimal] == "double"){
				if(Number.isNaN(value)){
					throw new InvalidValueError("validation-invalidValueType", fieldName,value)
				}
			}
		}else{
			if(!Number.isInteger(value)){
				throw new InvalidValueError("validation-invalidValueType", fieldName,value)
			}
		}
		
		const max = schemaFieldDef[Syntax.max]
		const min = schemaFieldDef[Syntax.min];
		if(max){
			if(value > max)
				throw new InvalidValueError("validation-exceedsMax", fieldName,value)
		}	
		
		if(min){
			if(value < min){
				throw new InvalidValueError("validation-belowMin", fieldName,value)
			}
		}
		
		if(schemaFieldDef[Syntax.enuma]){
			if(!schemaFieldDef[Syntax.enuma].includes(value)){
				throw new InvalidValueError("validation-notInOption", fieldName,value)
			}	
		}
	}
	
	validateSyntax(fieldName,schemaFieldDef){
		super.validateSyntax(fieldName,schemaFieldDef);		
		
		if(schemaFieldDef[Syntax.decimal] && !(schemaFieldDef[Syntax.decimal] == "float" || schemaFieldDef[Syntax.decimal] == "double")){
				throw new InvalidSchemaError("Invalid decimal type for field".concat(fieldName))
		} 
		
		
		if(schemaFieldDef[Syntax.min] || schemaFieldDef[Syntax.max]){
			var min = schemaFieldDef[Syntax.min]
			var max = schemaFieldDef[Syntax.max]
			
			if(schemaFieldDef[Syntax.decimal]){
				if(schemaFieldDef[Syntax.decimal] == "float"){
					if(min){
						var parsedVal = parseFloat(min)
						if(Number.isNaN(parsedVal)){
							throw new InvalidSchemaError("Invalid value min value on fieldName ".concat(fieldName))
						}	
					}
					if(max){
						var parsedVal = parseFloat(max)
						if(Number.isNaN(parsedVal)){
							throw new InvalidSchemaError("Invalid value max value on fieldName ".concat(fieldName))
						}	
					}
					
				}else if(schemaFieldDef[Syntax.decimal] == "double"){
					if(min){
						if(Number.isNaN(min)){
							throw new InvalidSchemaError("Invalid value min value on fieldName ".concat(fieldName))
						}
					}
					if(max){
						if(Number.isNaN(max)){
							throw new InvalidSchemaError("Invalid value max value on fieldName ".concat(fieldName))
						}
					}
				}
			}else{
				if(min){
					if(!Number.isInteger(min)){
							throw new InvalidSchemaError("Invalid value min value on fieldName ".concat(fieldName))
					}
				}
				if(max){
					if(!Number.isInteger(max)){
							throw new InvalidSchemaError("Invalid value max value on fieldName ".concat(fieldName))
					}
				}
			}
		}
		
		if(schemaFieldDef[Syntax.enuma]){
			for(var val in schemaFieldDef[Syntax.enuma]){
				if(typeof val != "number"){
					throw new InvalidSchemaError("Invalid enum value for field" + fieldName)
				}	
			}
		}
	}
}
