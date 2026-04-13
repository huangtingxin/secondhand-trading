package com.secondhand.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class WechatUtil {

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    public Map<String, String> code2Session(String code) {
        String url = String.format(
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
            appid, secret, code
        );

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            CloseableHttpResponse response = httpClient.execute(httpGet);
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jsonObject = JSON.parseObject(result);
            
            Map<String, String> map = new HashMap<>();
            map.put("openid", jsonObject.getString("openid"));
            map.put("session_key", jsonObject.getString("session_key"));
            return map;
        } catch (Exception e) {
            throw new RuntimeException("微信登录失败", e);
        }
    }

    public String getPhoneNumber(String code) {
        try {
            String accessToken = getAccessToken();
            String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + accessToken;
            
            String body = String.format("{\"code\":\"%s\"}", code);
            
            try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
                org.apache.http.client.methods.HttpPost httpPost = new org.apache.http.client.methods.HttpPost(url);
                httpPost.setHeader("Content-Type", "application/json");
                httpPost.setEntity(new org.apache.http.entity.StringEntity(body));
                
                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    String result = EntityUtils.toString(response.getEntity());
                    JSONObject jsonObject = JSON.parseObject(result);
                    
                    if (jsonObject.getInteger("errcode") == 0) {
                        JSONObject phoneInfo = jsonObject.getJSONObject("phone_info");
                        return phoneInfo.getString("phoneNumber");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private String getAccessToken() {
        String url = String.format(
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
            appid, secret
        );

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            CloseableHttpResponse response = httpClient.execute(httpGet);
            String result = EntityUtils.toString(response.getEntity());
            JSONObject jsonObject = JSON.parseObject(result);
            return jsonObject.getString("access_token");
        } catch (Exception e) {
            throw new RuntimeException("获取AccessToken失败", e);
        }
    }
}
