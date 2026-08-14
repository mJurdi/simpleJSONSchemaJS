
export class SchemaLoader{
	_basePath

	loadSchema(schemaName){
		return new Promise((resolve, reject) => {
			var url = this._basePath.concat("/",schemaName,".json")	
			$.ajax({
				url:url, 
				method:"GET",
				dataType: 'json',
				beforeSend: function(xhr) {
					
				},
				success: function(response,status){
					resolve(response)
				},
				error:function(xhr,status,error){
					reject(error)
				}
			})  
		})
	}
	
	
	setPath(path){
		this._basePath = path
	}
	
}
