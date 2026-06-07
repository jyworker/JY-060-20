package com.myweb.backend.utils;

import com.alibaba.fastjson.JSONObject;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Map;

public class PropertiesUtils {
    public static JSONObject ymlToJsonObject(File file) {
        JSONObject jsonObject = new JSONObject();
        Map<String, Object> propertiesMap = null;
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            Yaml yaml = new Yaml();
            propertiesMap = yaml.load(fileInputStream);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        jsonObject.putAll(propertiesMap);
        return jsonObject;
    }
}
