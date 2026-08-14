

export class InvalidValueError extends Error {
	
	_fieldName
	_fieldValue
	_msgCode
	
	constructor(msgCode, fieldName, fieldValue){
		super()
		this._msgCode = msgCode
		this._fieldName = fieldName
		this._fieldValue = fieldValue
	}
	
	getMsgCode(){
		return this._msgCode
	}
	
	getFieldName(){
		return this._fieldName
	}
	
	getFieldValue(){
		return this._fieldValue	
	}
}
