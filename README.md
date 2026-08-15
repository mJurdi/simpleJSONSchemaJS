<a id="readme-top"></a>

# Schematics - Beta pre-release


<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
    </li>
    <li><a href="#dependencies">Dependencies</a></li>
    <li><a href="#getting-started">Getting Started</a></li>
    <li><a href="#json-schema-specifications">JSON Schema Specifications</a>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#customizing/overriding-schematics">Customizing/Overriding Schematics </a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#contributing">Contributing</a></li>
    <li><a href="#license">License</a></li>
    <li><a href="#acknowledgments">Acknowledgments</a></li>
  </ol>
</details>


<!-- ABOUT THE PROJECT -->
## About The Project

Schematics is a schema library that allows you to define a schema, with an implementation available in java and javascript. 
The purpose of a schematics schema 

* Basic Data input validation to enforce limits
* Blueprint to model all your entities
* Be able to instantly build UI components that integrate with the backend with forms and views based on the schema. WidgetSpawn project coming soon!
* Able to quickly generate the backbone of load tests and automated tests based on your Schemas, projects that do this are coming in the future!
* Splitting fields into sections
* Full support for schema inheritance from day 1
* Enforcing read and write acls for authorization on sections and on the whole schema

It does so mainly with a JSON schema but you could also parse the schema from a different format if the parsing will eventually match the json schema format .

Benefits of the Schematics library 
* No AI Slop, No AIs were used or harmed or communities drained of their drinking water during the making of this library, it is all hand crafted
* It is very simple with No magic, pragmatically easy to modify and understand.
* It is easy to extend, modify and customize based on your needs and wants
* It is built with very little dependencies
* You model your Schemas once and you can hit the ground running using java and javascript
* Sister libraries that are coming soon that will make your development life or that of your AI  a lot easier, less time consuming and error prone.


<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Dependencies
### Java 
   Jackson Library only for parsing JSON Schemas if you are using the default SchemaLoader. I will remove that dependency or make it easier to manage before the first release even though Jackson is very widely used and reliable.
   
### Javascript 

   No dependencies , NodeJS not yet supported but I'll add support for NodeJS soon and sooner upon request.

<!-- GETTING STARTED -->
## Getting Started

  This project is still in beta, The first release artifacts will come soon!

Java version can be built with maven with your favorite IDE
JavaScript will be built with npm and I'll later add a script to minify it for browsers


## Default Schema File Structure 

Schemas will be loaded from under the Base Path with their unique Schema Name. Schematics will not look for Schemas under folders under the base Path     
basePath/ 
├── schemaName.json               

it's unrecommended to use too many folders before reaching your Schemas to avoid latency if you choose to use an NFS server to host your schemas
This can be changed or overriden by using your own SchemaLoader, you could store the schemas in a DB as blobs, details below.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## JSON Schema Specifications
<a href="#json-schema-specifications"></a>

```json
{
  "readACL": <Array> or <String>,
  "writeACL": <Array> or <String>,
  "extends":<String>,
  "sections":{
    <sectionName>: {
      "readACL": <Array> or <String>,
      "writeACL": <Array> or <String>,
      "fields": {
        <fieldName>: <TypeObject>
      }
    }
  }
  "fields":{
    <fieldName>:<TypeObject>
  }
}

```
<sectionName> and <fieldName> should be a string value
The value of extends should be the name of an existing schema under the basepath, Schematics will auto add it when adding the child
More metadata key value pairs can be added at the top next to fields and sections and extends in the future

### String type  TypeObject

```json
 {
   "type": "string",
    "onCreation": <Boolean>
     "locked": <Boolean>,,
    "required":<Boolean>,
    "maxLength": <Integer>,
    "enuma":<Array<String>>,
     "regex":"<String>
 }
```
* type - Defines the type of field , it should be "string" if you want a field of string type - Mandatory 
* onCreation - Boolean that determins whether or not this field would be required upon creating the entity but not on update
* locked  - Boolean if onCreation is set to true setting locked to true makes you unable to update the field once the entity is created, so the field would only be set onCreation and never again
* required - Boolean if set to true the field must be passed when an entity is created and every time it is updated
* maxLength - Max allowed length of the string. although this is not mandatory it's highly recommended you always set this to put limits on the strings in your entity-  
              if not passed the default maxLength is 250 characters
* enuma - Array of strings of allowed values for this property
* regex - It should be a valid regular expression passed as a string

### Numeric Type TypeObject

!warning this might change before the first release, still needs to be reviewed and tested in how practical/pragmatic, you can blame javascript for this and some voodoo practices with numbers.
You can always create an integer type double and float types and add them to Schematics if you prefer that details down below 

```json
{
  "type":"numeric"  
  "onCreation": <Boolean>,
  "required":<Boolean>,
  "locked":<Boolean>,
  "decimal":<String - "float" or "double">,
  "min": <Integer> or <Float> or <Double> depending on decimal,
  "max": <Integer> or <Float> or <Double> depending on decimal ,
  "enuma":<Array<Integer>> or <Array<Float>> or <Array<Double>> ,
}
```
* type - Defines the type of field , it should be "numeric" if you want a field of numeric type - Mandatory 
* onCreation - Boolean that determins whether or not this field would be required upon creating the entity but not on update
* locked  - Boolean if onCreation is set to true setting locked to true makes you unable to update the field once the entity is created, so the field would only be set when the entity is created and never again
* required - Boolean if set to true the field must be passed when an entity is created and every time it is updated
* decimal - String should be "float" or "double" if not passed the numeric value will be validated as an integer and if passed it'll be validated as float or double depending on the value
* min - Integer Float or Double depending on the value of decimal - This determins the minimum allowed value
* max - Integer Float or Double depending on the value of decimal - This determins the max allowed value
* enuma - Array of Integer Float Double depending on the value of decimal

### Numeric Range type TypeObject

```json
{
  "type":"numericRange"  
  "onCreation": <Boolean>,
  "required":<Boolean>,
  "locked":<Boolean>,
  "decimal":<String - "float" or "double">,
  "min": <Integer> or <Float> or <Double> depending on decimal,
  "max": <Integer> or <Float> or <Double> depending on decimal ,
  "enuma":<Array<Integer>> or <Array<Float>> or <Array<Double>> 
}
```
* type - Defines the type of field , it should be "numericRange" if you want a field of numeric range type - Mandatory 
* onCreation - Boolean that determins whether or not this field would be required upon creating the entity but not on update
* locked  - Boolean if onCreation is set to true setting locked to true makes you unable to update the field once the entity is created, so the field would only be set when the entity is created and never again
* required - Boolean if set to true the field must be passed when an entity is created and every time it is updated
* decimal - String should be "float" or "double" -  if not passed the numeric value will be validated as an integer and if passed it'll be validated as float or double depending on the value
* min - Integer Float or Double depending on the value of decimal - This determins the minimum allowed value
* max - Integer Float or Double depending on the value of decimal - This determins the max allowed value

Note the value of this field type would be an object {min:<Integer> or <Float> or <Double> ,max :<Integer> or <Float> or <Double>)

### Array Type TypeObject

```json
{
  "type":"array",  
  "onCreation": <Boolean>,
  "required":<Boolean>,
  "locked":<Boolean>,
  "maxItems":<Integer>,
  "items":<TypeObject>,
  "isUnique":<Boolean>
}
```

* type - Defines the type of field , it should be "array" if you want a field of the array type - Mandatory 
* onCreation - Boolean that determins whether or not this field would be required upon creating the entity but not on update
* locked  - Boolean if onCreation is set to true setting locked to true makes you unable to update the field once the entity is created, so the field would only be set when the entity is created and never again
* required - Boolean if set to true the field must be passed when an entity is created and every time it is updated
* maxItems - Integer- the max number of items you are allowed to pass in the array
* items  -  Object - it should be Type Object of any described above so if you added a String type object the rules of that type apply to all items added to the array.
* isUnique - Boolean - if set to true  then all the values in the array should be unique else duplicates would be allowed

## Example of JSON Schema Definition

Steve.json  
```json
{
  "readACL": "nobody",
  "writeACL": "nobody",
  "sections":{
    "identity": {
      "readACL": "group:stevens",
      "writeACL": "group:stevens",
      "fields": {
        "firstName": {
          "type": "string",
          "onCreation": true,
          "maxLength": 100,
          "locked": true
        },
        "lastName": {
          "type": "string",
          "onCreation": true,
          "maxLength": 200
        },
        "age": {
          "type": "numeric",
          "min": 1,
          "max": 110
        },
        "height": {
          "type": "numeric",
          "decimal": "float"
        },
        "email": {
          "type": "string",
          "regex": "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$"
        },
        "gender": {
          "type": "array",
           "items":{
             "type": "string",
             "enum": [
               "M",
               "F"
             ]
           },
          "maxItems": 2,
          "uniqueItems": true
        }
      }
    },
    "usefulness": {
      "fields": {
        "occupation": {
          "type": "array",
          "maxItems": 10,
          "items": {
            "type": "string"
          },
          "uniqueItems": true
        }
      }
    }
  },
  "fields": {
      "hobbies": {
        "type": "array",
        "maxItems": 10,
        "items": {
          "type": "string",
          "enum": [
            "Weekend Disco",
            "Shitty Turkish Soap Operas"
          ]
        },
        "uniqueItems": true

      },
    "soylentGreenAlloc": {
        "type": "array",
        "items": {
          "type": "numeric",
          "enum": [
              100,200
          ]
      },
      "uniqueItems": true,
      "required": true
    }
  }
}


```
Steven.json 

```json
{
  "extends": "steve",
  "readACL":"group:stevenson",
  "writeACL":"group:stevenson",
  "fields": {
    "hobbies": {
      "type": "array",
      "maxItems": 10,
      "items": {
        "type": "string",
        "enum": [
          "Girlfriend's Coronation Street",
          "Shitty Turkish Soap Operas",
          "Facebook slop Brain Melting",
          "Messing with peoples' lives",
          "Enjoying Stolen Water Quota from Girlfriend",
          "Doing girlfriend's dirty work via organized crime and terrorist groups"
        ]
      },
      "uniqueItems": true
    },
    "soylentGreenAlloc": {
      "type": "array",
      "items": {
        "type": "numeric",
        "enum": [
          400,500
        ]
      },
      "uniqueItems": true,
      "required": true
    }
  }
}

```

<!-- USAGE EXAMPLES -->
## Usage
### Java
Upon starting your server, You just need to create a Schematics singleton and pass it the basePath if you are using the default SchemaLoader.
Schematics will automatically find the schemas under the base path with <schemaName>.json and resolve extensions by finding and adding the parent schemas or fail if they aren't there
```Java
  String basePath = "basePathOnYourServerMaybeOnYourNFSServer"
  Schematics schematics = new Schematics(basePath);
```

Warning! Schematics add Schema is not yet thread safe but I will make it thread safe before the first release, so adding schemas must be done on server startup,
it should only add 1ms to 50ms to your server startup depending on how many schemas you have and their size

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Javascript - Browser 
!Warning! Within an async function as not all browsers support top level await

```Javascript
Schematics.setPath("path to where your schemas reside")
Schema mySchema = await Schematics.addSchema("schemaName") //tis is async on the browser may god help you in your quest 

```
<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Customizing/Overriding Schematics 
### Using your own SchemaLoader
#### Java
You just need to create a class that extends SchemaLoader.java and then call schematics.setSchemaLoader(yourSchemaLoader)
You need to implement how you find the json schema or maybe some other format and parse it into a Map  while keeping in line with the specs above

### Overriding the Syntax and Validation Behavior for each type 
So you are not really happy with some or all of the schema syntax, need a feature that is not yet implemented.
Fret Not, Schematics runs on two types of Visitors, the type Visitors and the global Visitors(that is under review) 
* TypeVisitors generally validate the syntax, visit/validate the data of one specific field type 
* GlobalVisitors generally provide options that are available on all types and need to have all the passed data to do their validation so for example required is built as a global visitor

#### Java

Step 1 - Write your ValidationVisitor it must be implement TypeValidationVisitor.java

```java
public class CustomValidationVisitor implements TypeValidationVisitor {

    

    @Override
    public void visit(String fieldName, Object value,Map<String,Object> fieldSchemaSyntax) throws ValidationException {
      //validate the value based on fieldSchemaSyntax 
    
    }

    @Override
    public void validateSyntax(String fieldName, Map<String, Object> fieldSchemaSyntax) throws InvalidSchemaException{
        
          //validate Syntax of the field syntax by accessing fieldSchemaSyntax

    }

```

Step 2- Assign it to the type you want to override as follows 

```java

CustomValidationVisitor visitor = new CustomValidationVisitor()
schematics.setTypeValidationVisitor("string",visitor)

```

#### Javascript 
Same thing happens in javascript first you build the typeVisitor as follows 
```javascript

import {TypeValidationVisitor} from './TypeValidationVisitor.js';
import {InvalidSchemaError} from '../../errors/InvalidSchemaError.js';
import {InvalidValueError} from '../../errors/InvalidValueError.js';
import {Syntax} from '../../syntax/KissDyftv4Syntax.js';

export class MyStringVisitor extends TypeValidationVisitor{
	visit(fieldName, value , schemaFieldDef){
    //implement value validation based on the schemaFieldDef which the field definition 
  }

  validateSyntax(fieldName,schemaFieldDef){
    //implement syntax validation of the schemaFieldDef which is the field definition
  }
	
	
}
```
Then you simply add MyStringVisitor as the type Visitor for type string

```javascript
MyStringVisitor visitor = new MyStringVisitor()
schematics.setTypeValidationVisitor("string",visitor)

```
And Voila now your visitor is handle syntax validation and validation for that type 

### Adding new Types
#### Java
```java

CustomValidationVisitor visitor = new CustomValidationVisitor()
schematics.setTypeValidationVisitor("myNEwType",visitor)

```
#### Javascript
```javascript
MyVisitor visitor = new MyVisitor()
schematics.setTypeValidationVisitor("myCustomType",visitor)
```

<!-- ROADMAP -->
## Roadmap 

Objectives to finish before the first release 

- [ ] More testing to find bugs
- [ ] move basePath to a configuration file rather than passing it in the constructor
- [ ] Add Boolean Type
- [ ] Add Date type
- [ ] Add Long type
- [ ] Add deleteACL
- [ ] Add the ability to add  a description to every field to document them/what they are/ what they do
- [ ] Add Schema Versions to help manage schema changes in deployments along with strategies with dealing with deployments and schema changes
- [ ] Review global validation visitors design in practice
- [ ] Add the ability to generate pojos from schematics json schemas using java poet, pojos will instantiate by taking a map of fields with json schema field names and turn them into pojos
      with the right property names and types protobuff style 
- [ ] Add Automated Tests (That's very important/critical)
- [ ] Make Adding Schematics schemas thread safe and add the ability to reload schemas without having to restart the server taking the pojo generation strategy into account
- [ ] Add detailed API docs for java
- [ ] Add Support for NodeJS , this will be given higher priority upon request if you insist on using javascript in your backend without worrying about an npm worm stealing your boss's AWS credentials.

See the [open issues](https://github.com/othneildrew/Best-README-Template/issues) for a full list of proposed features (and known issues).

<p align="right">(<a href="#readme-top">back to top</a>)</p>



<!-- CONTRIBUTING -->
## Contributing
Before you even contribute, kindly avoid pushing any AI Slop for review. no AI in this library no exceptions. AI should use this library to reduce error and slop.

Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

If you have a suggestion that would make this better, please fork the repo and create a pull request. You can also simply open an issue with the tag "enhancement".
Don't forget to give the project a star unless you hate it which is totally great, please let us know why you hate it so we can make it better! Thanks again!

1. Fork the Project
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
5. Open a Pull Request

We would love to get feedback and kisses to make this library even more simple and easy to use

<!-- LICENSE -->
## License

Distributed under the MIT License. See `LICENSE.txt` for more information. 

<p align="right">(<a href="#readme-top">back to top</a>)</p>


<!-- ACKNOWLEDGMENTS -->
## Acknowledgments

<p align="right">(<a href="#readme-top">back to top</a>)</p>


