import {StringVisitor} from "./validation/type/StringVisitor.js";
import {NumericVisitor} from "./validation/type/NumericVisitor.js";
import {NumericRangeVisitor} from "./validation/type/NumericRangeVisitor.js";
import {ArrayVisitor} from "./validation/type/ArrayVisitor.js";
import {Syntax} from "./syntax/KissDyftv4Syntax.js";
import {InvalidSchemaError} from "./errors/InvalidSchemaError.js";
import {ACLVisitor} from "./validation/ACLVisitor.js";
import {SectionVisitor} from "./validation/SectionVisitor.js";
import {RequiredVisitor} from "./validation/global/RequiredVisitor.js"
import {OnCreationVisitor} from "./validation/global/OnCreationVisitor.js"

export class SchemaValidator {
	_typeValidationVisitors = new Map() 
	_globalValidationVisitors = {}
	_globalDescriptors= {}
	_aclVisitor
	_sectionVisitor
	
	constructor(){
		
		const requiredValidationVisitor = new RequiredVisitor()
		Object.assign(this._globalDescriptors,requiredValidationVisitor.getDescriptor())
		const onCreationValidationVisitor = new OnCreationVisitor()
		Object.assign(this._globalDescriptors,onCreationValidationVisitor.getDescriptor())
		this._globalValidationVisitors[Syntax.required]= requiredValidationVisitor
		this._globalValidationVisitors[Syntax.onCreation] = onCreationValidationVisitor
		
		this._typeValidationVisitors.set(Syntax.typeString, new StringVisitor());
		this._typeValidationVisitors.set(Syntax.typeNumeric, new NumericVisitor());
		this._typeValidationVisitors.set(Syntax.typeNumericRange,new NumericRangeVisitor());
		this._typeValidationVisitors.set(Syntax.typeArray, new ArrayVisitor());
		this._typeValidationVisitors.values().forEach(typeValidationVisitor => {
			typeValidationVisitor.addGlobalValidationDefFields(this._globalDescriptors)	
		})
		
		this._aclVisitor = new ACLVisitor();
		this._sectionVisitor = new SectionVisitor();
	}
	
	validateSectionDef(section){
		this._sectionVisitor.validateDefinition(section);
	}
	
	validateFieldDefSyntax(fieldName, fieldsDef){		
		const type = fieldsDef.type;
		if(!type){		
			throw new InvalidSchemaError("Invalid schema");
		}
		const validationVisitor = this.getTypeValidationVisitor(type);
		validationVisitor.validateSyntax(fieldName,fieldsDef);		
	}
	
	validateGlobal(data,fieldDefs,isUpdate){
		for(var fieldName in fieldDefs){
			for(var index in this._globalValidationVisitors){
				this._globalValidationVisitors[index].visit(fieldName, data,fieldDefs[fieldName],isUpdate);		
			}
		}
	}
	
	validateGlobal(fieldName,data,fieldDefs,isUpdate){
		for(var index in this._globalValidationVisitors){
			this._globalValidationVisitors[index].visit(fieldName, data,fieldDefs,isUpdate);		
		}
	}
	
	validate(data,fieldDefs, isUpdate){
		this.validateGlobal(data,fieldDefs,isUpdate)
		
		for(var fieldName in data){
			if(!fieldsDefs[fieldName]){
				return false;
			}
			const fieldDef = fieldsDef[fieldName];
			const type = fieldDef.type;
			const visitor = this.getTypeValidationVisitor(type);
			visitor.visit(fieldName,data[fieldName],fieldDef);
		}
	}
	
	validateField(fieldName, fieldDef, value,isUpdate){	
		const type = fieldDef.type;
		const visitor = this.getTypeValidationVisitor(type);
		visitor.visit(fieldName,value,fieldDef);
	}
	
	getTypeValidationVisitor(type){
		const validationVisitor = this._typeValidationVisitors.get(type);
		if(!validationVisitor){
			throw new InvalidSchemaError("Invalid Schema , Invalid type " + type);
		}
		return validationVisitor
	}
	
	getGlobalValidationVisitor(attribute){
		this._globalValidationVisitors.get(attribute);
	}
	
	setTypeValidationVisitor(type,validationVisitor){
		validationVisitor.addGlobalValidationDefFields(this._globalDescriptors)
		this._typeValidationVisitors.set(type,validationVisitor);
	}
	
	setGlobalValidationVisitor(attribute, validationVisitor){
		Object.assign(this._globalDescriptors,validationVisitor.getDescriptor())
		for(var typeValidationVisitor in this._typeValidationVisitors.values()){
			this._typeValidationVisitor.addGlobalValidationDefFields(this._globalDescriptors)	
		}
		this._globalValidationVisitors.set(attribute,validationVisitor);
	}
	
	getACLVisitor(){
		return this._aclVisitor
	}
	
	setACLVisitor(aclVisitor){
		this._aclVisitor = aclVisitor
	}
	
}
