package com.sca.portrait.controller;

import com.sca.common.constant.ApiConstant;
import com.sca.common.model.ApiResponse;
import com.sca.portrait.model.dto.PersonProfileDTO;
import com.sca.portrait.model.entity.PersonProfile;
import com.sca.portrait.model.vo.PersonProfileVO;
import com.sca.portrait.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人物画像控制器
 * 提供人物画像的 CRUD 接口
 */
@Tag(name = "人物画像管理", description = "人物画像的创建、查询、更新、删除接口")
@RestController
@RequestMapping(ApiConstant.API_PREFIX + "/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    @Operation(summary = "创建人物画像")
    @PostMapping
    public ApiResponse<PersonProfileVO> create(@RequestBody PersonProfileDTO dto) {
        PersonProfileVO vo = personService.createProfile(dto);
        return ApiResponse.success("人物画像创建成功", vo);
    }

    @Operation(summary = "根据ID查询人物画像")
    @GetMapping("/{id}")
    public ApiResponse<PersonProfileVO> getById(@PathVariable String id) {
        PersonProfileVO vo = personService.getProfileById(id);
        return ApiResponse.success(vo);
    }

    @Operation(summary = "查询人物画像列表")
    @GetMapping
    public ApiResponse<List<PersonProfileVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        List<PersonProfileVO> list = personService.listProfiles(keyword, page, size);
        return ApiResponse.success(list);
    }

    @Operation(summary = "更新人物画像")
    @PutMapping("/{id}")
    public ApiResponse<PersonProfileVO> update(
            @PathVariable String id,
            @RequestBody PersonProfileDTO dto) {
        PersonProfileVO vo = personService.updateProfile(id, dto);
        return ApiResponse.success("人物画像更新成功", vo);
    }

    @Operation(summary = "删除人物画像")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        personService.deleteProfile(id);
        return ApiResponse.success("人物画像已删除", null);
    }
}
