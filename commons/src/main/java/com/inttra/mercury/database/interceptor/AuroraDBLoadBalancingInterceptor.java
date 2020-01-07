package com.inttra.mercury.database.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.BaseStatementHandler;
import org.apache.ibatis.executor.statement.RoutingStatementHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Properties;

@Slf4j
@Intercepts({
        @Signature(method = "prepare", type = StatementHandler.class, args = {Connection.class, Integer.class })
})
public class AuroraDBLoadBalancingInterceptor implements Interceptor {

    private static final String FIELD_NAME_DELEGATE = "delegate";
    private static final String FIELD_NAME_MAPPED_STATEMENT = "mappedStatement";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (invocation.getTarget() instanceof RoutingStatementHandler) {
            RoutingStatementHandler statementHandler = (RoutingStatementHandler) invocation.getTarget();
            Connection connection = (Connection)invocation.getArgs()[0];
            if (SqlCommandType.SELECT.equals(getSqlCommandType(statementHandler))) {
                connection.setReadOnly(true);
            }
            else {
                connection.setReadOnly(false);
            }
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        log.debug("set properties called.");
    }

    private SqlCommandType getSqlCommandType(RoutingStatementHandler statementHandler) throws Exception {
        if (statementHandler != null) {
            BaseStatementHandler delegate = (BaseStatementHandler) getValueByFieldName(statementHandler, FIELD_NAME_DELEGATE);
            if (delegate != null) {
                MappedStatement mappedStatement = (MappedStatement) getValueByFieldName(delegate, FIELD_NAME_MAPPED_STATEMENT);
                if (mappedStatement != null) {
                    return mappedStatement.getSqlCommandType();
                }
            }
        }
        return SqlCommandType.UNKNOWN;
    }

    /**
     * Get the field based on its fieldName
     *
     * @param obj
     * @param fieldName
     * @return
     */
    private Field getFieldByFieldName(Object obj, String fieldName) {
        for (Class<?> superClass = obj.getClass(); superClass != Object.class; superClass = superClass
                .getSuperclass()) {
            try {
                return superClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
            }
        }
        return null;
    }

    /**
     * Gets the value of a field of an object
     *
     * @param obj
     * @param fieldName
     * @return
     * @throws SecurityException
     * @throws NoSuchFieldException
     * @throws IllegalArgumentException
     * @throws IllegalAccessException
     */
    private Object getValueByFieldName(Object obj, String fieldName)
            throws SecurityException, NoSuchFieldException,
            IllegalArgumentException, IllegalAccessException {
        Field field = getFieldByFieldName(obj, fieldName);
        Object value = null;
        if (field != null) {
            if (field.isAccessible()) {
                value = field.get(obj);
            } else {
                field.setAccessible(true);
                value = field.get(obj);
                field.setAccessible(false);
            }
        }
        return value;
    }

}
