import {InvalidSchemaError} from '../../errors/InvalidSchemaError.js';

//abstract class do not use it only extend it
export class GlobalValidationVisitor{
	
	getDescriptor(){
		var descriptor = { }
		 descriptor[Syntax.required] ="boolean"
		 return descriptor
	}
	
	visit(fieldName,data,schemaFieldDef,isUpdate){
		//
	}
}
