package com.copyctrl.campus.portal.dto;

import com.copyctrl.campus.common.domain.User;
import com.copyctrl.model.CampQuestion;
import lombok.Data;

/**
 * @author:JH
 * @version:1.0
 */
@Data
public class QuestionDTO extends CampQuestion {
    private User user;
}
