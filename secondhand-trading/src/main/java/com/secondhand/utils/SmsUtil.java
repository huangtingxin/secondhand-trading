package com.secondhand.utils;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
public class SmsUtil {

    @Value("${aliyun.sms.accessKeyId:}")
    private String accessKeyId;

    @Value("${aliyun.sms.accessKeySecret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.signName:二手交易平台}")
    private String signName;

    @Value("${aliyun.sms.templateCode:SMS_123456789}")
    private String templateCode;

    // 存储验证码，key=手机号, value={code, expireTime}
    private static final Map<String, Map<String, Object>> codeCache = new HashMap<>();

    /**
     * 发送短信验证码
     */
    public boolean sendSms(String phone) {
        try {
            // 测试阶段：固定验证码123456
            String code = "123456";
            
            // 保存到缓存（有效期5分钟）
            Map<String, Object> codeInfo = new HashMap<>();
            codeInfo.put("code", code);
            codeInfo.put("expireTime", System.currentTimeMillis() + 5 * 60 * 1000);
            codeCache.put(phone, codeInfo);

            System.out.println("===========================================");
            System.out.println("【短信验证码】手机号: " + phone + ", 验证码: " + code);
            System.out.println("===========================================");

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 验证短信验证码
     */
    public boolean verifyCode(String phone, String code) {
        Map<String, Object> codeInfo = codeCache.get(phone);
        if (codeInfo == null) {
            return false;
        }

        // 检查是否过期
        long expireTime = (Long) codeInfo.get("expireTime");
        if (System.currentTimeMillis() > expireTime) {
            codeCache.remove(phone);
            return false;
        }

        // 验证验证码
        String savedCode = (String) codeInfo.get("code");
        if (savedCode.equals(code)) {
            // 验证成功后删除验证码（一次性使用）
            codeCache.remove(phone);
            return true;
        }

        return false;
    }

    /**
     * 调用阿里云短信API发送短信
     */
    private boolean sendAliyunSms(String phone, String code) {
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyId)
                    .setAccessKeySecret(accessKeySecret);
            config.endpoint = "dysmsapi.aliyuncs.com";

            Client client = new Client(config);

            SendSmsRequest request = new SendSmsRequest()
                    .setPhoneNumbers(phone)
                    .setSignName(signName)
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":\"" + code + "\"}");

            SendSmsResponse response = client.sendSms(request);
            
            return "OK".equals(response.getBody().getCode());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
