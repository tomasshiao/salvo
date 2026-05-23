package com.codeoftheweb.salvo.utils;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Utils {
    private Utils(){}
    
    public static Map<String,Object> makeMap (String key, Object value){
        Map<String, Object> mapaCreado = new LinkedHashMap<>();
        mapaCreado.put (key, value);
        return mapaCreado;
    }
}
