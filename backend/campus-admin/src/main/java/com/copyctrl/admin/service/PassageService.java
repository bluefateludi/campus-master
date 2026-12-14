package com.copyctrl.admin.service;

import com.copyctrl.admin.dto.PassageDTO;
import com.copyctrl.model.CampPassage;

import java.util.List;

/**
 * @author:JH
 * @version:1.0
 */
public interface PassageService {
    /**
     *
     * @return
     */
    int addPassage(CampPassage passage);

    int updatePassage(CampPassage passage,PassageDTO old);

    int deletePassage(PassageDTO passageDTO);

    List<CampPassage> getallPassages();

    List<CampPassage> getByKind(String kind);
}
