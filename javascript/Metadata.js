export class Metadata{ 
	_readACL
	_WriteACL
	_extend 
	
	construction(extend,readACL,writeACL){
		this._extend = extend
		this._readACL = readACL
		this._writeACL = writeACL
	}
	
	getReadACL(){
		return this._readACL;
	}
	
	getWriteACL(){
		return this._writeACL;
	}
	
	getExtend(){
		return this._extend;
	}
}
