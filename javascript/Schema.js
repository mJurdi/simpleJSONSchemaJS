import {Factory} from './Factory.js';
import {InvalidSchemaError} from './errors/InvalidSchemaError.js';
import {Syntax} from './syntax/KissDyftv4Syntax.js';

export class Schema{
	_defaultFields = {};
	_fields = {};
	_sections;
	_metadata = {};
	_fieldSectionMap = new Map();
	_requiredFields = new Set(); //ugly code so review global validation visitors design or make this work off global validation visitor/generic if that proves necessary down the line and is not over kill
	_onCreationFields = new Set(); //ugly code so review global validation visitors design or make this work off global validation visitor/generic if that proves necessary down the line and is not over kill
	_validator = Factory.getSchemaValidator();
	
	constructor(rawSchema){
		const sections = rawSchema.sections;
		const dfields = rawSchema.fields;
		
		for(var sectionName in sections){
			const section = sections[sectionName];
			this._validator.validateSectionDef(section);
			for(fieldName in section.fields){
				
				const field = section.fields[fieldName];
				//temporary until decision post reviewing global validation visitors and making sure they aren't over kill, 
				//I think we could add more global validation visitors for fields whose input validation depends on other fields but then again that would be post basic input validation business logic so maybe out of scope of this library
				if(field[Syntax.required]){
					this._requiredFields.add(fieldName);
				}
				
				if(field[Syntax.onCreation]){
					this._onCreationFields.add(fieldName);
				}
				
				if(this._fields[fieldName]){
					throw new InvalidSchemaError("Duplicate fieldName ${fieldName} across multiple sections");
				}
				
				this._validator.validateFieldDefSyntax(fieldName,field);
				this._fieldSectionMap.set(fieldName,sectionName);
			}
			Object.assign(this._fields,section.fields);
		}
		
		this._sections = sections;
		
		for(var fieldName in dfields){
			this._validator.validateFieldDefSyntax(fieldName,dfields[fieldName]);
		}
		Object.assign(this._defaultFields,dfields);
		Object.assign(this._fields, dfields);	
		this._metadata = Factory.getMetadataResolver().resolveMetadata(rawSchema)
	}
	
	validateGlobal(fieldName, data,isUpdate){
		this._validator.validateGlobal(fieldName,data,this._fields[fieldName],isUpdate)
	}
	
	validateField(fieldName,value,currentData,isUpdate){
		var globalValidationFields = this.getGlobalValidationFields()
		var futureData = {...currentData} ///yeah TODO: scrap or redesign/KISS  global Validation it's ok on the server but on the front-end it sucks or I have to rethink it
		futureData[fieldName] = value
		if(globalValidationFields.has(fieldName)){
			this._validator.validateGlobal(fieldName,futureData,this._fields[fieldName],isUpdate)	
		}
		this._validator.validateField(fieldName,this._fields[fieldName],value,isUpdate);
	}
	
	validate(data,isUpdate){
		this._validator.validate(data,this._fields,isUpdate);
	}
	
	getFieldDef(fieldName){
		return this._fields[fieldName];
	}
	
	getFieldReadACL(fieldName){
		if(this._fieldsSectionMap[fieldName]){
			if(this._fieldsSectionMap[fieldName].readACL){
				return this._fieldsSectionMap[fieldName].readACL;
			}
		}
		
		if(metadata.getReadACL()){
			return metadata.getReadACL();
		}
		
		return "nobody";
	}
	
	getFieldWriteACL(fieldName){
		if(this._fieldsSectionMap[fieldName]){
			if(this._fieldsSectionMap[fieldName].writeACL){
				return this._fieldsSectionMap[fieldName].writeACL;
			}
		}
		
		if(metadata.getWriteACL()){
			return metadata.getWriteACL();
		}
		return "nobody";
	}
	
	isFieldRequired(fieldName){
		return this._requiredFields.has(fieldName);
	}
	
	isFieldOnCreation(fieldName){
		return this._onCreationFields.has(fieldName);	
	}
	
	
	getGlobalValidationFields(){
		//ugly TODO: review global validation visitors cull it if it's overkill and has no other use cases
		var fields = new Set()
		fields = fields.union(this._requiredFields)
		fields = fields.union(this._onCreationFields)
		return fields	
	}
	
	getSectionFields(sectionName){
	   if(!sectionName){
		 return this._defaultFields;
	   }
	   return this._sections[sectionName].fields;
	}
	
	getSections(){
		return this._sections;	
	}
	
	getFields(){
		return this._fields
	}
	
	isSectionReadAllowed(sectionName, username,groups,owner){
		var acl
		if(sectionName != null && this._sections[sectionName]){
			var section = this._sections[sectionName]
	
			if(section[Syntax.readACL]){
				acl = section[Syntax.readACL]
			}else{
				acl = this._metadata[Syntax.readACL]
			}
		}else{
			acl = this._metadata[Syntax.readACL]
		}
		
		return this._validator.getACLVisitor().visit(acl,username,groups,owner)
		
	}
	
	isFielReadAllowed(fieldName, username,groups,owner){
		var sectionName
		if(this._fieldSectionMap.has(fieldName)){
			var sectionName = this._fieldSectionMap.get(fieldName)	
		}
		return this.isSectionReadAllowed(sectionName,username,groups,owner)
		
	}
	
	isEntityReadAllowed(username,groups,owner){
		if(!this._isEmpty(_defaultFields)){
			var acl = this._metadata[Syntax.readACL]
			var isAllowed = this._validator.getACLVisitor().visit(acl,username,groups,owner)
			if(isAllowed)
				return true
		}
		//check if there are any readable sections
		for(var section in this._sections){
			var isAllowed = this.isSectionReadAllowed(section,username,groups,owner)
			if(isAllowed)
				return true
		}
		return false
	}
	
	isSectionWriteAllowed(sectionName,username,groups,owner){
		var acl
		if(sectionName != null && this._sections[sectionName]){
			var section = this._sections[sectionName]
	
			if(section[Syntax.writeACL]){
				acl = section[Syntax.writeACL]
			}else{
				acl = this._metadata[Syntax.writeACL]
			}
		}else{
			acl = this._metadata[Syntax.writeACL]
		}
		
		return this._validator.getACLVisitor().visit(acl,username,groups,owner)
	}
	
	
	isFieldWritedAllowed(sectionName, username,groups,owner){
		var sectionName
		if(this._fieldSectionMap.has(fieldName)){
			var sectionName = this._fieldSectionMap.get(fieldName)	
		}
		return this.isSectionWriteAllowed(sectionName,username,groups,owner)
	}
	
	isEntityWriteAllowed(sectionName, username,groups,owner){
		if(!this._isEmpty(this._defaultFields)){
			var acl = this._metadata[Syntax.writeACL]
			var isAllowed = this._validator.getACLVisitor().visit(acl,username,groups,owner)
			if(isAllowed)
				return true
		}
		//check if there are any readable sections
		for(var section in this._sections){
			var isAllowed = this.isSectionWriteAllowed(section,username,groups,owner)
			if(isAllowed)
				return true
		}
		return false
	}
	
	_isEmpty(obj) {
		//TODO move this to some utility class
		for (const prop in obj) {
			if (Object.hasOwn(obj, prop)) {
				return false;
			}
		}
		return true;
	}		
}
