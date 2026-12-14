package com.example.campus.search.controller;

import cn.hutool.json.JSONUtil;
import com.copyctrl.campus.common.domain.PassageDTO;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * @author:JH
 * @version:1.0
 */
@RestController
@RequestMapping("/delete")
public class DeleteController {
    @Autowired
    private RestHighLevelClient esClient;

    @DeleteMapping ("/{passage}")
    public void delete(@PathVariable String passage){
        PassageDTO passageDTO = JSONUtil.toBean(passage, PassageDTO.class);
        // 1.准备Request      // DELETE /hotel/_doc/{id}
        DeleteRequest request = new DeleteRequest("passages", passageDTO.getId().toString());
        try {
            esClient.delete(request, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
