package madJesters.schematics.validation;

import madJesters.schematics.InvalidSchemaException;
import java.util.List;
import java.util.regex.Pattern;

public class ACLVisitor {

    public void validateSyntax(Object acl) throws InvalidSchemaException{
        if(acl instanceof String){
            validateACL((String)acl);
        }else if (acl instanceof List){
            List<String> acls = (List)acl;
            for(String entry:acls){
                validateACL(entry);
            }
        }else{
            throw new InvalidSchemaException("Invalid acl value type");
        }
    }

   public boolean visit(Object acl, String username,List groups,String owner) throws InvalidSchemaException{
       if(acl instanceof String){
            return isUserAllowed((String)acl,username,groups,owner);
       }else if (acl instanceof List){
           List<String> acls = (List)acl;
           for(String entry:acls){
                boolean isAllowed = isUserAllowed(entry,username,groups,owner);
                if(isAllowed)
                    return true;
           }
           return false;
       }else {
           //this shouldn't happen but for extra security
           throw new InvalidSchemaException("Invalid acl value type");
       }
    }

    /**
     * Validates ACL values with the possible values being:
     * !Important : you should prevent users from having the usernames authenticated all anonymous those should be unavailable
     * username
     * group:[name of the group]
     * authenticated - all authenticated users of all groups
     * all - all users so unauthenticated/anonymous users and authenticated users
     * anonymous - same as all so users are who are unauthenticated
     * nobody - only super users  with admin group are allowed
     * owner - owner the owner of the entity is allowed
     *
     * @param acl
     * @throws InvalidSchemaException
     */
    protected void validateACL(String acl) throws InvalidSchemaException{
        Pattern aclPattern = Pattern.compile("(^group:[0-9A-Za-z\\-_]*)|^([0-9A-Za-z\\-_]*)$");
        if(!aclPattern.matcher(acl).matches()){
            throw new InvalidSchemaException("Invalid acl ".concat(acl));
        }
    }

    protected boolean isUserAllowed(String acl, String username,List<String> groups,String owner){
        switch(acl){
            case "nobody":{
                if(groups.contains("admin")){
                    return true;
                }
                if(owner != null) {
                    if (username.equals(owner)) {
                        return true;
                    }
                }
                return false;
            }
            case "authenticated":{
                if(username.equals("anonymous")){
                    return false;
                }
                return true;
            }
            case "anonymous":
            case "all" :
                return true;
            default:{
                if(groups.contains("admin")){
                    return true;
                }

                if(acl.startsWith("group:")){
                    String aclGroup =acl.split(":")[1];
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
