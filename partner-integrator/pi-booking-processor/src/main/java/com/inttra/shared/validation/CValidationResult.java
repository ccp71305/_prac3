package com.inttra.shared.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import java.util.Map;
/*
import java.util.Arrays;
import com.inttra.common.ERuntime;
import com.inttra.common.resource.CResourceFactory;
import com.inttra.common.resource.CResourceGroup;
import com.inttra.common.resource.EResourceNotFound;
import com.inttra.common.system.CModule;
import com.inttra.common.util.CStringUtil;
import com.inttra.shared.core.CSessionContext;
import com.inttra.shared.xlog.CXLogCacheService;
import com.inttra.shared.xlog.CXLogCode;
import com.inttra.shared.xlog.NXLogSeverity;
*/
public class CValidationResult {
	/* JPV
  protected boolean success=true;
  protected List<CValidationMessage> messages=new ArrayList<CValidationMessage>();
  protected NXLogSeverity highest=null;
  protected CResourceGroup resourceBundle=null;
  protected Locale locale=null;
  
  protected String _resourceName=null;
  protected String _name=null;
  
  protected	static final String DEL_KEY_VALUE="^";
  protected	static final String DEL_EACH="~";
  
  public String getName()
  {
	  return _name;
  }
  
  public String getResourceName()
  {
	  return _resourceName;
  }
  
  public CValidationResult(String name,CModule cModule, String strResourceName,Locale localeObj )
  {
	  _name=name+"_"+cModule.getName();
	  if (strResourceName != null)
	  {
		  resourceBundle = CResourceFactory.getInstance().getResourceGroup(cModule, strResourceName);
		  _resourceName=strResourceName;
		  if (resourceBundle == null )
		  throw new ERuntime("Resource Bundle is not found for given module : "+cModule.getName() + " and resource name : "+strResourceName);
	  }
	  locale=localeObj;
  }
  
  public CValidationResult(String name,CModule cModule, String strResourceName)
  {
     this(name,cModule,strResourceName,null);	  
  }
  
  public CValidationResult(String name, CModule cModule)
  {
     this(name,cModule,null);	  
  }


  protected void changeSeverity(NXLogSeverity severity)
  {
	  //fix for qc# 9145 duplicate tp account was created, because this function used to check
	  //for NXLogSeverity.Fatal only.  I added check for NXLogSeverity.Error.
	  highest=severity;
	  if ( severity  == NXLogSeverity.Fatal || severity  == NXLogSeverity.Error){
		  success=false;
	  }	  
  }
  
  public CValidationMessage[] getMessages()
  {
	  CValidationMessage[] arr = new CValidationMessage[messages.size()];
	  messages.toArray(arr);
	  return arr;
  }
  
  public void appendMessages(CValidationMessage[] messages)
  {	  
	  this.messages.addAll(Arrays.asList(messages));
  }
  
  public String[] getFormattedMessages()
  {
	  String[] arr = new String[messages.size()];
	  Iterator<CValidationMessage> it = messages.iterator();
	  int i=0;
	  while (it.hasNext())
			  {
		        arr[i++] = it.next().getFormattedMessage();
			  }
	  return arr;
  }
  
  public void addFormattedMessage(int nKey,String strMessage)
  {
	  CXLogCode code=getXLogCode(nKey);
	  CValidationMessage message= new CValidationMessage(strMessage,nKey,code.getSeverity());
	  messages.add(message);
	  
  }
  
  public void addMessage(IValidationErrorCode errorCode,String... params)
  {
	  if ( errorCode.getFields().length > params.length )
	 		throw new RuntimeException("the fields are not properly set for the xlog error message"+errorCode.getName());
			
			String[] parameters = new String[errorCode.getFields().length * 2 ];
			int k=0;
			for (int i=0;i < errorCode.getFields().length; i++)
			{
			    	parameters[k++] = errorCode.getFields()[i];
			    	parameters[k++] = params[i];
			}
			
		addMessage(errorCode.getCode(),parameters);	
			
			
  }
  
  public void addMessage(int nKey, String...params)
  {
	  if (locale == null) {
		  if ( CSessionContext.currentSession() == null )
			  throw new ERuntime("Current session context is not initialized !!! ");
		  locale= CSessionContext.currentSession().getLocale();
	  }
	  
	  if (resourceBundle == null)
		  throw new ERuntime("Resource Bundle is not found to format the message : " + nKey + " for the validation result "+getName());
	  
	  //Null tokens should be replaced with empty strings
	  String[] strTokens = new String[params.length];
	  for (int i = 0, n = params.length; i < n; i++) {
		  if (params[i] == null) strTokens[i] = "";
		  else strTokens[i] = params[i];
	  }
		
	  CXLogCode code=getXLogCode(nKey); 
	  String strKey = Integer.toString(nKey);
	  String strMessage = resourceBundle.getMessage(locale, strKey,strTokens); //params);
	  CValidationMessage message= new CValidationMessage(strMessage,nKey,code.getSeverity(),strTokens); //params);
	  messages.add(message);  
  }
  
  public void addTransformMessage(int nKey, int commonKey, String... params) {
		if (locale == null) {
			if (CSessionContext.currentSession() == null)
				throw new ERuntime(
						"Current session context is not initialized !!! ");
			locale = CSessionContext.currentSession().getLocale();
		}

		if (resourceBundle == null)
			throw new ERuntime(
					"Resource Bundle is not found to format the message : "
							+ nKey + " for the validation result " + getName());

		String strKey = Integer.toString(nKey);		
		String strActualKey = null;		
		
		try {
			strActualKey = resourceBundle.getMessage(locale, strKey);
			if(strActualKey.indexOf(DEL_EACH) != -1) {
				Map<Integer, String> map = getErrorCodeMap(strActualKey);
				if(map != null && !map.isEmpty()) {
					int paramLength = params.length/2;
					strActualKey = map.get(paramLength);
					if(CStringUtil.nullOrBlank(strActualKey)) {
						strActualKey = map.get(new Integer(0));
					}
				} 
			}
			
		} catch (EResourceNotFound er) {
			// to set the actual key to common key
		}
		
		if(CStringUtil.nullOrBlank(strActualKey)) {
			strActualKey = String.valueOf(commonKey);
		}

		int nActualKey;
		try {
			nActualKey = Integer.parseInt(strActualKey);
		} catch (NumberFormatException ex) {
			//if the mapped key is message, use the input key as the xlog code directly
			nActualKey = nKey;
			
		}

		// Null tokens should be replaced with empty strings
		String[] strTokens = new String[params.length];
		for (int i = 0, n = params.length; i < n; i++) {
			if (params[i] == null)
				strTokens[i] = "";
			else
				strTokens[i] = params[i];
		}

		CXLogCode code = getXLogCode(nActualKey);
		String strMessage = resourceBundle.getMessage(locale, Integer.toString(nActualKey),
				strTokens);
		CValidationMessage message = new CValidationMessage(strMessage,
				nActualKey, code.getSeverity(), strTokens);
		messages.add(message);
	
	}
  
  public Map<Integer, String> getErrorCodeMap(String str)
	{	  	
	  	Map<Integer, String> map = new HashMap<Integer, String>();
		if (str == null) return map;
		
		String[] elements = str.split(DEL_EACH);
		int k=0;
		for (int i=0;i < elements.length;i++)
		{
			int index = elements[i].indexOf(DEL_KEY_VALUE);
			if(index != -1) {
				String code = elements[i].substring(0,index);
				String length = elements[i].substring(index+1);
				Integer lengthObj = new Integer(0);
				if(!CStringUtil.nullOrBlank(length)) {
					lengthObj = Integer.parseInt(length);				
				}
				if(!map.containsKey(lengthObj)) {
					map.put(lengthObj, code);
				}
			}
		}
		return map;
	}
  
  public void addMessage(int nKey, String[] astr, String...strParams) {
		String[] astrNew = null;
		int nSize 	= 0;
		int nCounter= 0;
		if( astr != null )
			nSize += astr.length;
		if( strParams != null )
			nSize += strParams.length;

        astrNew = new String[nSize];
		if( astr != null && astr.length > 0 ) {
			for( String str : astr )
				astrNew[nCounter++] = str;
		}
		if( strParams != null && strParams.length > 0 ) {
			for( String str : strParams ) 
				astrNew[nCounter++] = str;
		}
		addMessage(nKey, astrNew);
  }
  
  private CXLogCode getXLogCode(int nKey)
  {
	  CXLogCacheService cache = CXLogCacheService.getInstance();
	  CXLogCode code = cache.getXLogCode(nKey);
	  if (code == null)
		   throw new ERuntime("XLOG Error Code is not found in the XLOG Error code table : "+nKey);
	  if  ( (highest == null) || (!highest.isHigherPriorityThan(code.getSeverity())) )
	  {
		  changeSeverity(code.getSeverity());
	  }
	  return code;
  }
  
  public void addFormattedMessage(String strMessage)
  {
	  CValidationMessage message= new CValidationMessage(strMessage);
	  messages.add(message);
  }
public boolean isSuccess() {
	return success;
}
public void setSuccess(boolean success) {
	this.success = success;
}
  
  
  
  */
}
