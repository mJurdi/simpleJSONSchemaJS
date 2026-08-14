import {TypeValidationVisitor} from './TypeValidationVisitor.js';
import {InvalidSchemaError} from '../../errors/InvalidSchemaError.js';
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';
import {Factory} from '../../Factory.js';

export class ArrayVisitor extends TypeValidationVisitor{

	constructor(){
		super()
		this._fieldSchemaDefinition[Syntax.size] = "number"
		this._fieldSchemaDefinition[Syntax.items] = "object"
		this._fieldSchemaDefinition[Syntax.isUnique] = "boolean"
		this._fieldSchemaDefinition[Syntax.maxItems]= "number"
	}

	visit(fieldName,  value, schemaFieldDef){
		if(!Array.isArray(value)){
			throw new InvalidValueError("validation-invalidValueType", fieldName,value);
		}
		
		if(schemaFieldDef[Syntax.maxItems])
			if(value.length > schemaFieldDef[Syntax.maxItems]){
				throw new InvalidValueError("validation-arrayLength-exceeded", fieldName,value);
			}
		
		var visitor;
		// if the array item types is defined we need to get the visitor for this item
		if(schemaFieldDef[Syntax.items]){
			const itemSchema = schemaFieldDef[Syntax.items];
			visitor = Factory.getSchemaValidator().getTypeValidationVisitor(itemSchema.type);
		}else{
			//no definition of the type of items in the array defaults to String.
			visitor = Factory.getSchemaValidator().getTypeValidationVisitor(Syntax.typeString);
		}
		
		const isUnique =  schemaFieldDef[Syntax.isUnique];
		var uniqueItems;
		if(isUnique){
			uniqueItems = new Set();
		}
		
		for(var item in value){
			if(isUnique){
				if(uniqueItems.has(value[item])){
					throw new InvalidValueError("validation-duplicateItems", fieldName,value);
				}
				uniqueItems.add(value[item]);
			}
			visitor.visit(fieldName,value[item],schemaFieldDef);
		}			
	}	
	
	validateSyntax(fieldName,schemaFieldDef){
		super.validateSyntax(fieldName,schemaFieldDef);	
		if(schemaFieldDef[Syntax.items]){
			const itemSchema = schemaFieldDef[Syntax.items];
			const visitor = Factory.getSchemaValidator().getTypeValidationVisitor(itemSchema.type);
			visitor.validateSyntax(fieldName,schemaFieldDef[Syntax.items]);
		}
	}
}
