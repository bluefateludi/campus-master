package com.example.campus.search.controller;

import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.domain.PassageDTO;
import org.apache.http.HttpHost;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * @author:JH
 * @version:1.0
 */
@RestController
@RequestMapping("/update")
public class UpdateController {
    @PutMapping("/{passage}")
    public void add(@PathVariable String passage){
        PassageDTO passageDTO = JSONUtil.toBean(passage, PassageDTO.class);
        // 1.准备Request
        IndexRequest request = new IndexRequest("passages").id(passageDTO.getId().toString());
        // 2.准备请求参数DSL，其实就是文档的JSON字符串
        request.source(passage, XContentType.JSON);
        try(RestHighLevelClient client= new RestHighLevelClient(RestClient.builder(
                HttpHost.create("http://1.14.107.219:9200")
        ));) {
            // 3.发送请求
            client.index(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
