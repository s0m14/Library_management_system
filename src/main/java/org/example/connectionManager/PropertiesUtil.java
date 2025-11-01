package org.example.connectionManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesUtil {
    private static final Properties prop = new Properties();

    static{
        loadProperties();
    }

    public static String getProperty(String key){
        return prop.getProperty(key);
    }

    public static void loadProperties(){
        try(InputStream inputStream = PropertiesUtil.class.getClassLoader().getResourceAsStream("application.properties")){
            prop.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
