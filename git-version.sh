# read key/value pair from $1 - git.properties
# write commons/src/main/java/com/inttra/mercury/resources/util/AppVersion.java
# used as version info in mercury services/ping
 
while IFS='=' read -r key value
do
  eval ${key//[.-]/}=\${value}
done < "$1"

# read gitcommitmessagefull key and escape \n \ "
gitcommitmessagefull=${gitcommitmessagefull//\\n/ }
gitcommitmessagefull=${gitcommitmessagefull//\\/}
gitcommitmessagefull=${gitcommitmessagefull//\"/}
if [ -n "$2" ]; then
  echo -e "\n{\n\
           \"branch\": \"$gitbranch\",\n\
           \"commitId\": \"$gitcommitid\",\n\
           \"commitMessageFull\": \"${gitcommitmessagefull}\",\n\
           \"commitTime\": \"${gitcommittime//\\/}\",\n\
           \"buildTime\": \"${gitbuildtime//\\/}\",\n\
           \"buildVersion\": \"${RELEASE_NAME}\"\n\
}" > $2/src/main/resources/appversion.json

cat $2/src/main/resources/appversion.json

else
  echo -e "package com.inttra.mercury.resources.util;\n\n\
  import lombok.Value;\n\
  import java.util.Properties;\n\
  \n\
  @Value\n\
  public class AppVersion {\n\
      private final String branch=\"$gitbranch\";\n\
      private final String commitId=\"$gitcommitid\";\n\
      private final String commitMessageFull=\"${gitcommitmessagefull}\";\n\
      private final String commitTime=\"${gitcommittime//\\/}\";\n\
      private final String buildTime=\"${gitbuildtime//\\/}\";\n\
      private final String buildVersion=\"${RELEASE_NAME}\";\n\
  }\n" > commons/src/main/java/com/inttra/mercury/resources/util/AppVersion.java

  cat commons/src/main/java/com/inttra/mercury/resources/util/AppVersion.java
fi