import {Factory} from '../Factory.js'

export class SectionVisitor{
	
	validateDefinition(section){
		//we are not gonna handle validating fields here to avoid looping over 
		//the fields too many times as we have the need to arrange the fields in Schema.js
		
		if(!section.fields){
			throw new InvalidSchemaError("Section has no fields");
		}
		const aclVisitor =  Factory.getSchemaValidator().getACLVisitor();
		if(section.readACL){
			aclVisitor.validateDefinition(section.readACL);	
		}
		
		if(section.writeACL){
			aclVisitor.validateDefinition(section.writeACL);
		}
	}
}
