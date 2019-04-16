package com.inttra.mercury.common.util;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;

public class CMapParams extends CParams {
    Map<String, Object> _map;

    public CMapParams() {
        _map = new HashMap<String, Object>();
    }

    public CMapParams(Map<String, Object> map) {
        _map = map;
    }

    public CMapParams(CMapParams params) {
        _map = new HashMap<String, Object>(params._map.size());
        _map.putAll(params._map);
    }

    public CMapParams(Properties map) {
        _map = new Hashtable<String, Object>(map.size());
        Enumeration en = map.keys();
        while (en.hasMoreElements()) {
            Object o = en.nextElement();
            _map.put((String) o, map.get(o));
        }
    }

    public CParams clone() {
        return new CMapParams(this);
    }

    public void clear() {
        _map.clear();
    }

    protected Object read(String name) {
        return _map.get(name);
    }

    public Map<String, Object> getParams() {
        return _map;
    }

    public int size() {
        return _map.size();
    }

    protected void write(String name, Object value) {
        _map.put(name, value);
    }

    /**
     * @return Returns iterator of parameter names
     * @author Taras Klinchik
     * @since 2.0
     **/
    public Iterator<String> names() {
        return _map.keySet().iterator();
    }
}
