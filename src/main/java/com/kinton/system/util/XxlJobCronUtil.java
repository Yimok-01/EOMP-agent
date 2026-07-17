package com.kinton.system.util;

import com.alibaba.fastjson2.JSONObject;
import com.kinton.system.domain.XxlJobInfo;
import com.kinton.system.service.XxlJobInfoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.List;

@Component
public class XxlJobCronUtil {


    RestTemplate restTemplate = new RestTemplate() ;
    @Resource
    private XxlJobInfoService xxlJobInfoService;

    @Value("${xxl.job.admin-addresses}")
    private String xxlAdmin;

    @Value("${xxl.job.admin-username}")
    private String username;

    @Value("${xxl.job.admin-password}")
    private String password;

    public boolean updateJobCron(int jobId, String newCron) {
        try {
            // 1. 登录获取完整鉴权Cookie
            HttpHeaders loginHeaders = new HttpHeaders();
            loginHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            MultiValueMap<String, String> loginMap = new LinkedMultiValueMap<>();
            loginMap.add("userName", username);
            loginMap.add("password", password);
            HttpEntity<MultiValueMap<String, String>> loginRequest = new HttpEntity<>(loginMap, loginHeaders);
            ResponseEntity<String> loginResponse = restTemplate.postForEntity(xxlAdmin + "/login", loginRequest, String.class);

            // 修复：获取完整的Cookie字符串（拼接所有Set-Cookie值）
            List<String> cookies = loginResponse.getHeaders().get("Set-Cookie");
            if (cookies == null || cookies.isEmpty()) {
                System.err.println("登录失败，未获取到Cookie");
                return false;
            }
            String cookieStr = String.join("; ", cookies);
            XxlJobInfo jobInfo = xxlJobInfoService.getById(jobId);
            // 2. 构造完整的更新参数（抓包获取的必填字段）
            MultiValueMap<String, String> updateMap = new LinkedMultiValueMap<>();
            // 核心必填字段（根据实际抓包结果调整）
            updateMap.add("id", String.valueOf(jobId));          // 任务ID
            updateMap.add("jobCron", newCron);
            updateMap.add("scheduleConf", newCron);
            updateMap.add("scheduleType", jobInfo.getScheduleType()); // Cron表达式
            updateMap.add("jobGroup", String.valueOf(jobInfo.getJobGroup()));                      // 执行器分组ID（必填）
            updateMap.add("jobDesc", jobInfo.getJobDesc());                 // 任务描述（必填）
            updateMap.add("executorHandler", jobInfo.getExecutorHandler());  // 执行器Handler（必填）
            updateMap.add("executorRouteStrategy", jobInfo.getExecutorRouteStrategy());     // 路由策略
            updateMap.add("misfireStrategy", jobInfo.getMisfireStrategy());      // 错过执行策略
            updateMap.add("glueType", jobInfo.getGlueType());
            // 运行模式（BEAN/GLUE）
            // 其他可选字段（根据实际任务配置补充）
            updateMap.add("author", jobInfo.getAuthor());
            updateMap.add("alarmEmail", jobInfo.getAlarmEmail());
            updateMap.add("executorParam", jobInfo.getExecutorParam());
            updateMap.add("executorBlockStrategy", jobInfo.getExecutorBlockStrategy());

            // 3. 发送更新请求（携带完整Cookie）
            HttpHeaders updateHeaders = new HttpHeaders();
            updateHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            updateHeaders.add("Cookie", cookieStr); // 传入完整Cookie

            HttpEntity<MultiValueMap<String, String>> updateRequest = new HttpEntity<>(updateMap, updateHeaders);
            ResponseEntity<String> updateResponse = restTemplate.postForEntity(xxlAdmin + "/jobinfo/update", updateRequest, String.class);

            // 4. 打印详细响应信息（排查问题）
            System.out.println("更新接口响应状态：" + updateResponse.getStatusCode());
            System.out.println("更新接口响应体：" + updateResponse.getBody());

            // 5. 校验响应结果
            JSONObject result = JSONObject.parseObject(updateResponse.getBody());
            if (result.getIntValue("code") != 200) {
                System.err.println("更新失败，错误信息：" + result.getString("msg"));
                return false;
            }
            return true;

        } catch (Exception e) {
            System.err.println("更新Cron异常：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}