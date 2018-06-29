package com.inttra.mercury.booking.util;

import java.beans.FeatureDescriptor;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import javax.el.ArrayELResolver;
import javax.el.BeanELResolver;
import javax.el.CompositeELResolver;
import javax.el.ELContext;
import javax.el.ELResolver;
import javax.el.ExpressionFactory;
import javax.el.FunctionMapper;
import javax.el.ListELResolver;
import javax.el.MapELResolver;
import javax.el.ValueExpression;
import javax.el.VariableMapper;

import com.inttra.mercury.util.CollectionSupport;
import com.sun.el.ExpressionFactoryImpl;

/** Utility methods for dealing with localized strings. */
public class MessageSupport {

    private String bundleName;

    private ConcurrentMap<Locale, ResourceBundle> messages =
        new ConcurrentHashMap<Locale, ResourceBundle>();

    private ExpressionFactory expressionFactory = new ExpressionFactoryImpl();

    public MessageSupport(String bundleName) {
        this.bundleName = String.format("i18n/%s", bundleName);
    }

    /** Create a new ELContext with the supplied variables as key/value pairs. */
    public static final ELContext newELContext(Object... kvs) {

        return new ELContext() {

            private CompositeELResolver resolver = new CompositeELResolver();
            private FunctionMapper functionMapper = new FunctionMapperImpl();
            private VariableMapper variableMapper = new VariableMapperImpl();

            {
                resolver.add(new ELResolverImpl(CollectionSupport.map(kvs)));
                resolver.add(new ArrayELResolver(true));
                resolver.add(new MapELResolver(true));
                resolver.add(new BeanELResolver(true));
                resolver.add(new ListELResolver(true));
            }

            @Override
            public ELResolver getELResolver() {
                return resolver;
            }

            @Override
            public FunctionMapper getFunctionMapper() {
                return functionMapper;
            }

            @Override
            public VariableMapper getVariableMapper() {
                return variableMapper;
            }
        };
    }

    public String getString(String key) {
        return getString(key, Locale.getDefault());
    }
    
    public String getString(String key, Locale locale) {
    	return getString(key, locale, String.format("Undefined key %s in locale %s", key, locale));
    }

    /** Get a String from the ResourceBundle wrapped by this class. */
    public String getString(String key, Locale locale, String ifMissing) {
        ResourceBundle resourceBundle =
            messages.computeIfAbsent(locale, x -> ResourceBundle.getBundle(bundleName, x));
        if (resourceBundle != null) {
            try {
                return resourceBundle.getString(key);
            } catch (MissingResourceException e) {
                return ifMissing;
            }
        } else {
            return String.format("No bundle available for %s in locale %s", bundleName, locale);
        }
    }
    
    public String resolveMessage(String key, ELContext context) {
        return resolveMessage(key, context, Locale.getDefault());
    }

    /**
     * Get a String from the ResourceBundle wrapped by this class and evaluate it as an EL expression.
     */
    public String resolveMessage(String key, ELContext context, Locale locale) {
        return (String)
            expressionFactory
                .createValueExpression(context, getString(key, locale), String.class)
                .getValue(context);
    }

    static class VariableMapperImpl extends VariableMapper {

        private Map<String, ValueExpression> expressions = new HashMap<String, ValueExpression>();

        @Override
        public ValueExpression resolveVariable(String variable) {
            return expressions.get(variable);
        }

        @Override
        public ValueExpression setVariable(String variable, ValueExpression expression) {
            return expressions.put(variable, expression);
        }
    }

    public static class FunctionMapperImpl extends FunctionMapper {

    	public static final String PREFIX = "inttra";
    	
    	public static final String TRUNC_LOCAL_NAME = "trunc";
    	
    	private Map<String, Method> methods = new HashMap<String, Method>();
    	
    	public FunctionMapperImpl() {
    		try {
    			methods.put(TRUNC_LOCAL_NAME, getClass().getDeclaredMethod(TRUNC_LOCAL_NAME, Object.class));
    		}
    		catch (Exception e) {
    			throw new RuntimeException(e);
    		}
    	}
    	
    	public static final String trunc(Object obj) {
    		String value = String.valueOf(obj);
    		if (value != null && value.length() > 25) {
    			return value.substring(0, 25) + "...";
    		}
    		else {
    			return value;
    		}
    	}

    	public static final String doubleToCleanString(String value) {
            if (value != null && value.contains("E")) {
                String[] splitAtExponential = value.split("E");
                // Break exponential value into two double values and multiply to load into BigDecimal
                //and hence converting to non-exponential format.
                return BigDecimal.valueOf(Double.parseDouble(splitAtExponential[0]) *
                        Math.pow(10,Double.parseDouble(splitAtExponential[1])))
                        .toString();
            } else {
                return value;
            }
        }

        @Override
        public Method resolveFunction(String prefix, String localName) {
            if (PREFIX.equals(prefix)) {
            	return methods.get(localName);
            }
            else {
            	return null;
            }
        }
        
    }

    static class ELResolverImpl extends ELResolver {

        private Map<String, Object> root;

        private MapELResolver resolver = new MapELResolver(true);

        public ELResolverImpl(Map<String, Object> root) {
            this.root = root;
        }

        @Override
        public Class<?> getCommonPropertyType(ELContext context, Object base) {
            if (base == null) {
                return resolver.getCommonPropertyType(context, root);
            } else {
                return resolver.getCommonPropertyType(context, base);
            }
        }

        @Override
        public Iterator<FeatureDescriptor> getFeatureDescriptors(ELContext context, Object base) {
            if (base == null) {
                return resolver.getFeatureDescriptors(context, root);
            } else {
                return resolver.getFeatureDescriptors(context, base);
            }
        }

        @Override
        public Class<?> getType(ELContext context, Object base, Object property) {
            if (base == null) {
                return resolver.getType(context, root, property);
            } else {
                return resolver.getType(context, base, property);
            }
        }

        @Override
        public Object getValue(ELContext context, Object base, Object property) {
            if (base == null) {
                return resolver.getValue(context, root, property);
            } else {
                return resolver.getValue(context, base, property);
            }
        }

        @Override
        public boolean isReadOnly(ELContext context, Object base, Object property) {
            if (base == null) {
                return resolver.isReadOnly(context, root, property);
            } else {
                return resolver.isReadOnly(context, base, property);
            }
        }

        @Override
        public void setValue(ELContext context, Object base, Object property, Object value) {
            if (base == null) {
                resolver.setValue(context, root, property, value);
            } else {
                resolver.setValue(context, base, property, value);
            }
        }
    }
}
