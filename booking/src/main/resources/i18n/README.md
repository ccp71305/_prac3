Properties files loaded by ResourceBundle::getBundle must be encoded in 
ISO 8859-1 format, per the documentation (as of Java 8, this defaults to
UTF-8 in Java 9). If you are adding files here with non-ASCII characters,
be sure to process them using the `native2ascii` tool in the JDK before
committing.

