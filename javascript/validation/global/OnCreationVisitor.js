import {GlobalValidationVisitor} from "./GlobalValidationVisitor.js";
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from "../../syntax/KissDyftv4Syntax.js"

/**
 * 
 *  
 */
 
export class OnCreationVisitor extends GlobalValidationVisitor{
	
	getDescriptor(){
		 var descriptor = { }
		 descriptor[Syntax.onCreation] ="boolean"
		 descriptor[Syntax.locked] = "boolean"
		 return descriptor
	}
	
	visit(fieldName,data,schemaFieldDef,isUpdate){
		if(schemaFieldDef[Syntax.onCreation]){	
			if(schemaFieldDef[Syntax.locked]){
				if(data[fieldName] && isUpdate){
						throw new InvalidValueError("field-update-onCreation",fieldName)
				}
			}
		}
			
		if(!isUpdate && !data[fieldName]){
			throw new InvalidValueError("required-field-onCreation",fieldName)
		}
	}
}

