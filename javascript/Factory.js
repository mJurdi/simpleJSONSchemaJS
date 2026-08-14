import {SchemaValidator} from "./SchemaValidator.js"
import {MetadataResolver} from "./MetadataResolver.js"

class FactoryClazz{ 	
	_schemaValidator;
	_metadataResolver;	
	
	constructor(){
		this._schemaValidator =  new SchemaValidator()
		this._metadataResolver = new MetadataResolver()
	}
	
	getSchemaValidator(){
		return this._schemaValidator;
	}
	
	getMetadataResolver(){
		return this._metadataResolver;
	}
}


export const Factory = new FactoryClazz()
