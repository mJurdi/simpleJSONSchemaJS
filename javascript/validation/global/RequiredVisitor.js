import {GlobalValidationVisitor} from "./GlobalValidationVisitor.js";
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from "../../syntax/KissDyftv4Syntax.js"
/**
 * 
 * 
 */

export class RequiredVisitor extends GlobalValidationVisitor{
	
	getDescriptor(){
		 var descriptor = { }
		 descriptor[Syntax.required] ="boolean"
		 return descriptor
	}
	
	visit(fieldName,data,schemaFieldDef,isUpdate){
		if(schemaFieldDef[Syntax.required]){
			if(!data[fieldName]){
				throw new InvalidValueError("required-field",fieldName)
			 } 		
		}
	}
}
