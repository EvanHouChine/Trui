package com.truicompany.trui;


import android.content.Context;
import android.os.Environment;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import java.io.File;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.alibaba.fastjson.JSONException;
import com.truicompany.trui.model.Configs;
import com.truicompany.trui.tools.ConfigLoader;
import com.truicompany.trui.tools.ConfigSaved;

@RunWith(MockitoJUnitRunner.class)
public class ConfigSavedTest {

    @Mock
    Context mockContext;

    @Mock
    Configs mockConfigs;

    @Test
    public void testSaveConfig_Success() throws Exception {
        // 模拟外部存储目录可用
        //when(Environment.getExternalStorageDirectory()).thenReturn(new File("/mnt/sdcard"));
        // 模拟静态方法：Environment.getExternalStorageDirectory()
        //mockStatic(Environment.class);
        mockConfigs = ConfigLoader.loadConfig(null);
        // 测试正常保存流程
        assertTrue(ConfigSaved.saveConfig(mockContext, mockConfigs));
    }

    @Test
    public void testSaveConfig_NullContext() {
        // 测试context为null的情况
        assertFalse(ConfigSaved.saveConfig(null, mockConfigs));
    }

    @Test
    public void testSaveConfig_NullConfigData() {
        // 测试configData为null的情况
        assertFalse(ConfigSaved.saveConfig(mockContext, null));
    }

    @Test
    public void testSaveConfig_JSONException() throws Exception {
        // 模拟外部存储目录可用
        when(Environment.getExternalStorageDirectory()).thenReturn(new File("/mnt/sdcard"));
        // 模拟JSON序列化异常
        when(mockConfigs.toString()).thenThrow(new JSONException("Invalid config"));

        assertFalse(ConfigSaved.saveConfig(mockContext, mockConfigs));
    }

    @Test
    public void testSaveConfig_IOException() throws Exception {
        // 模拟外部存储目录不可用
        when(Environment.getExternalStorageDirectory()).thenThrow(new IOException("Storage not available"));

        assertFalse(ConfigSaved.saveConfig(mockContext, mockConfigs));
    }
}
