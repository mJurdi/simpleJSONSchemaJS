import {TypeValidationVisitor} from "./TypeValidationVisitor.js";
import {InvalidSchemaError} from "../../errors/InvalidSchemaError.js";
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';

export class NumericRangeVisitor extends TypeValidationVisitor{

	constructor(){
		super()
		this._fieldSchemaDefinition[Syntax.min] = "number"
		this._fieldSchemaDefinition[Syntax.max] = "number"
		this._fieldSchemaDefinition[Syntax.decimal] = "string"
	}
	
	visit(fieldName, value , schemaFieldDef){
		if(typeof value != "object"){
			throw new InvalidValueError("validation-invalidValueType", fieldName,value);
		}
		
		const min = value.min;
		const max = value.max;
		if(!min && !max){
			throw new InvalidValueError("validation-invalidValueType", fieldName,value);
		}
		
		if(schemaFieldDef[Syntax.decimal]){
			if(schemaFieldDef[Syntax.decimal] == "float"){
				if(min){
					var parsedFl = parseFloat(min)
					if(Number.isNaN(parsedVal)){
						throw new InvalidValueError("validation-invalidValueType", fieldName,value);
					}	
				}
				
				if(max){
					var parsedFl = parseFloat(max)
					if(Number.isNaN(parsedVal)){
						throw new InvalidValueError("validation-invalidValueType", fieldName,value);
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
		
		const schemaMin = schemaFieldDef[Syntax.min];
		const schemaMax = schemaFieldDef[Syntax.max];
		
		if(schemaMin){
			if(min < schemaMin || max < schemaMin)
				throw new InvalidValueError("validation-invalidMin", fieldName,value);
		}
		
		if(schemaMax){
			if(min > schemaMax || max > schemaMax)
				throw new InvalidValueError("validation-invalidMax", fieldName,value);
		}
	}
	
	validateSyntax(fieldName,schemaFieldDef){
		super.validateSyntax(fieldName,schemaFieldDef)
		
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
		
	}
}
