package com.copyctrl.feignapi.client;

import com.copyctrl.campus.common.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author:JH
 * @version:1.0
 */
@FeignClient(name = "campusportal", contextId = "portalDynamicClient", path = "/portal/dynamic")
public interface DynamicClient {
    @DeleteMapping("/{id}")
    public ApiResponse deleteDynamic(@PathVariable Integer id);
}
