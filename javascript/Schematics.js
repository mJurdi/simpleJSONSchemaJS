import {Syntax} from './syntax/KissDyftv4Syntax.js'
import {Schema} from "./Schema.js"
import {SchemaLoader} from "./SchemaLoader.js"
import {Factory} from "./Factory.js"

 class Schemas{ 

    _schemas = new Map()
	_status
	_schemaLoader
	
	constructor(){
		this._schemaLoader = new SchemaLoader()
		this.addSchema = this.addSchema.bind(this)
	}
	
	setPath(path){
		this._path = path;		
		this._schemaLoader.setPath(path)
	}
	
	/**
	 * Add a JSON Schema to Schemas from path, this path ideally should be a proxypass to your server api 
	 * which provides the JSON schemas stored in your backend and that you use in your backend
	 *  validation with the adjacent library for this schema written in your backend language
	 * 
	 * validates the loaded Schema and makes it available
	 * 
	 * @param name
	 * @param skipExtensionResolution defaults to false You could possibly add the parent fields to the child fields on the server(java API already does this) 
	 * and skip this on the front end for better performance.
	 */
	 
	async addSchema(name,skipExtensionResolution){
		if(this._schemas.has(name)){
			 return this.getSchema(name)
		}else{
			const rawSchema = await this._schemaLoader.loadSchema(name)
			if(!skipExtensionResolution && rawSchema[Syntax.extend]){
				const parentSchema  = await this.addSchema(rawSchema[Syntax.extend],false)
				const mergedSchema = this._resolveExtension(rawSchema,parentSchema)
				const schema = new Schema(mergedSchema)
				this._schemas.set(name,schema)
				return schema 
			 }else{
				const schema = new Schema(rawSchema)
				this._schemas.set(name,schema)
				return schema
			 }		
		}	
	} 
	
	/**
	 * returns a Schema object that can be used 
	 */
	getSchema(name){
		return this._schemas.get(name)
	}
	
	setSchemaLoader(schemaLoader){
		this._schemaLoader = schemaLoader
	}
	
	//resolve the schema inheritance by merging the fields of parent and child schemas
	_resolveExtension(schema,parentSchema){
		 var mergedSchema = {}
		 mergedSchema.fields = {}
		 mergedSchema.sections = {}
		 Object.assign(mergedSchema.fields, parentSchema.getSectionFields())
		 Object.assign(mergedSchema.sections, parentSchema.getSections())
		 Object.assign(mergedSchema.fields,schema.fields)
		 Object.assign(mergedSchema.sections,schema.sections)
		 return mergedSchema
	}
	
	setTypeValidationVisitor(type,visitor){
		Factory.getSchemaValidator().setTypeValidationVisitor(type,visitor)
	}
}

export const Schematics = new Schemas()
