import {InvalidSchemaError} from '../errors/InvalidSchemaError.js'


export class ACLVisitor{
	
	validateDefinition(aclValue){
		if(typeof aclValue == "string"){
				this._validateACL(aclValue)
		} else if(typeof aclValue == "object"){
			if(Array.isArray(aclValue)){
				for(index in aclValue){
					this._validateACL(aclValue[index])
				}
			
			}else{
				throw new InvalidSchemaError("Invalid acl value type")
			}
		}
	}	
	
	_validateACL(aclValue){
		if(!aclValue.match(/(^group:[0-9A-Za-z\-_\.\@]*)|^([0-9A-Za-z\-_\.@]*)$/)){
			throw new InvalidSchemaError("Invalid acl value")
		}
	}
	
	visit(acls,username,groups,owner){
		
		if(typeof acl == "object"){
			if(Array.isArray(aclValue)){
				for(var index in acls){
					var isAllowed = this._isUserAllowed(acls[index],username,groups,owner)
					if(isAllowed)
						return true
				}
			}		
		}else{
			return this._isUserAllowed(acls,username,groups,owner)
		}
				
	}
	
	_isUserAllowed(acl, username,groups,owner){
		switch(acl){
			case "nobody":{
				if(groups.contains("admin")){
					return true
				}
				if(owner != null){
					if(username == owner){
						return true;
					}
				}
				return false
			}
			case "authenticated":{
				if(username == "anonymous"){
					return false
				}
				return true
			}
			case "anonymous":
			case "all":
				return true
			default:{
				if(groups.contains("admin")){
					return true
				}
				
				if(acl.startsWith("group:")){
                    var aclGroup =acl.split(":")[1];
                    if(groups.contains(aclGroup)){
                        return true;
                    }
                    return false;
                }
                if(acl.equals(username)){
                    return true;
                }
                return false;
				
			}		
		}
		
	}
}
