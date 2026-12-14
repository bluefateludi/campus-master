package com.copyctrl.campus.common.utils;

import cn.hutool.json.JSONUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public class ObjectChangeUtil {
    public static <T> List<String> getJSONList(List<T> objects){
        List<String> jsonList = new ArrayList<String>();
        for (T object : objects) {
            jsonList.add(JSONUtil.toJsonStr(object));
        }
        return jsonList;
    }
}
