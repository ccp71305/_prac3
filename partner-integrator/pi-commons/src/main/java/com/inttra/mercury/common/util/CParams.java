package com.inttra.mercury.common.util;

import java.util.Iterator;

public abstract class CParams {
    protected abstract Object read(String name);

    protected abstract void write(String name, Object value);

    public abstract int size();

    public abstract void clear();

    public abstract CParams clone();

    /**
     * @return Returns iterator of parameter names
     * @author Taras Klinchik
     * @since 2.0
     */
    public abstract Iterator<String> names();

    public boolean exists(String name) {
        return read(name) != null;
    }

    public Object get(String name) throws EInvalidParameter {
        Object obj = read(name);
        if (obj == null)
            throw new EInvalidParameter("Mandatory param '" + name + "' was not found");

        return obj;
    }

    public Object get(String name, Object defaultValue) {
        Object obj = read(name);
        if (obj == null)
            return defaultValue;
        else
            return obj;
    }

    public String getString(String name) throws EInvalidParameter {
        return get(name).toString();
    }

    public String getString(String name, String defaultValue) {
        return get(name, defaultValue).toString();
    }

    public int getInt(String name) throws EInvalidParameter {
        try {
            return Integer.parseInt(getString(name));
        } catch (NumberFormatException n) {
            throw new EInvalidParameter("Param '" + name + "' can not be converted to integer value");
        }
    }

    public int getInt(String name, int defaultValue) throws EInvalidParameter {
        Object obj = read(name);
        if (obj == null)
            return defaultValue;

        try {
            return Integer.parseInt((String) obj);
        } catch (NumberFormatException n) {
            throw new EInvalidParameter("Param '" + name + "' can not be converted to integer value");
        }
    }

    public long getLong(String name) throws EInvalidParameter {
        try {
            return Long.parseLong(getString(name));
        } catch (NumberFormatException n) {
            throw new EInvalidParameter("Param '" + name + "' can not be converted to integer value");
        }
    }

    public long getLong(String name, long defaultValue) {
        try {
            return getLong(name);
        } catch (EInvalidParameter e) {
            return defaultValue;
        }
    }

    public boolean getBoolean(String name) throws EInvalidParameter {
        String b = getString(name).toUpperCase();
        return !(b.equals("0") || b.equals("FALSE"));
    }

    public boolean getBoolean(String name, boolean defaultValue) {
        try {
            return getBoolean(name);
        } catch (EInvalidParameter e) {
            return defaultValue;
        }
    }

    public String getFolderName(String name) throws EInvalidParameter {
        String folderName = getString(name);
        if (folderName.endsWith(java.io.File.separator))
            folderName = folderName.substring(0, folderName.length() - 1);

        return folderName;
    }

    public long getInterval(String name) throws EInvalidParameter {
        String val = getString(name);
        return CStringUtil.parseInterval(val);
    }

    public long getInterval(String name, long defaultValue) {
        try {
            return getInterval(name);
        } catch (EInvalidParameter e) {
            return defaultValue;
        }
    }

    public void setString(String strName, String strValue) {
        write(strName, strValue);
    }

    public void setObject(String strName, Object objValue) {
        write(strName, objValue);
    }

    public void setLong(String strName, long lValue) {
        write(strName, String.valueOf(lValue));
    }

    public void setInt(String strName, int nValue) {
        write(strName, String.valueOf(nValue));
    }

    public void merge(CParams p, boolean bOverwriteDups) {
        Iterator iter = p.names();
        while (iter.hasNext()) {
            String str = (String) iter.next();
            if (!exists(str) || (exists(str) && bOverwriteDups)) {
                try {
                    write(str, p.get(str));
                } catch (EInvalidParameter e) {/* should not occur */
                }
            }
        }
    }

    public String toString() {
        Iterator<String> iter = names();
        StringBuffer buf = new StringBuffer();
        while (iter.hasNext()) {
            String str = iter.next();
            buf.append(str + "=" + getString(str, "") + "\n");
        }
        return buf.toString();
    }
}
