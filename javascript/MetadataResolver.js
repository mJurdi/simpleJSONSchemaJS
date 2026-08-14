import {Syntax} from "./syntax/KissDyftv4Syntax.js"
import {InvalidSchemaError} from './errors/InvalidSchemaError.js'
import {Metadata} from './Metadata.js'
import {Factory} from './Factory.js'

export class MetadataResolver{

	resolveMetadata(schemaDef){		
		const extend = schemaDef[Syntax.extend]
		var readACL = schemaDef[Syntax.readACL]
		var writeACL = schemaDef[Syntax.writeACL]
		
		if(readACL == null){
			readACL = "nobody"
		}else{
			Factory.getSchemaValidator().getACLVisitor().validateDefinition(readACL)
		}
		
		if(writeACL == null){
			writeACL = "nobody"
		}else{
			Factory.getSchemaValidator().getACLVisitor().validateDefinition(writeACL)
		}
		
		return new Metadata(extend,readACL,writeACL);
	}	
}
