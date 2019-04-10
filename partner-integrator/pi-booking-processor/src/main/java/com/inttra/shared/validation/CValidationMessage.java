package com.inttra.shared.validation;

import java.util.Iterator;

import com.inttra.common.util.CMapParams;
import com.inttra.common.util.CParams;
import com.inttra.common.util.EInvalidParameter;
import com.inttra.shared.xlog.NXLogSeverity;

public class CValidationMessage {
  Integer key=null;
  String[] parameters=null;
  String message=null;
  NXLogSeverity severity=null;
  
public NXLogSeverity getSeverity()
{
	return severity;
}
public Integer getKey() {
	return key;
}
public void setKey(Integer key) {
	this.key = key;
}
  
//public void addParam(String key,String strValue)
//{
//   parameters.setString(key, strValue);	
//}
public CValidationMessage(Integer nKey){
	key=nKey;
}

public CValidationMessage(String strMessage){
   message=strMessage;	
}

public CValidationMessage(String strMessage , Integer nKey, NXLogSeverity sev,String... params){
	this(nKey);
	int len= params.length;
	message = strMessage;
	severity=sev;
	if ((len % 2) != 0)
		 throw new RuntimeException("CValidationMessage constructor error !!! Parameters should be key, value pair");
//	for (int i = 0 ; i < len ; i+=2)
//	{
//		parameters.setString(params[i],params[i+1]);
//	}
	parameters=params;
}

public String[] getParameters()
{
//	String[] p = new String[parameters.size()];
//	int i=0;
//	Iterator<String> names = parameters.names();
//	while (names.hasNext())
//	{
//		String name= names.next();
//		String value;
//		try {
//			value = parameters.getString(name);
//			p[i++]=name;
//			p[i++]=value;
//		} catch (EInvalidParameter e) {
//		}
//	}
//	return p;
	return parameters;
}

public String getFormattedMessage()
{
	return message; 
}
  
}
