package com.sca.portrait.service;

import com.sca.portrait.model.dto.PersonProfileDTO;
import com.sca.portrait.model.vo.PersonProfileVO;

import java.util.List;

/**
 * 人物画像服务接口
 */
public interface PersonService {

    /**
     * 创建人物画像
     */
    PersonProfileVO createProfile(PersonProfileDTO dto);

    /**
     * 根据ID查询人物画像
     */
    PersonProfileVO getProfileById(String id);

    /**
     * 查询人物画像列表
     */
    List<PersonProfileVO> listProfiles(String keyword, int page, int size);

    /**
     * 更新人物画像
     */
    PersonProfileVO updateProfile(String id, PersonProfileDTO dto);

    /**
     * 删除人物画像
     */
    void deleteProfile(String id);
}
