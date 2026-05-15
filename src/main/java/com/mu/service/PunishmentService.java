package com.mu.service;

import com.mybatisflex.core.service.IService;
import com.mu.pojo.dto.CreatePunishmentTypeReq;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.PunishReq;
import com.mu.pojo.entity.PunishmentType;
import com.mu.pojo.entity.UserPunishment;

import java.util.List;

public interface PunishmentService extends IService<UserPunishment> {

    List<PunishmentType> listTypes();

    void createType(CreatePunishmentTypeReq req);

    void deleteType(Integer id);

    void punish(PunishReq req);

    PageResult<UserPunishment> listPunishments(PageQuery req);

    void revoke(Long id);

    boolean isPunished(Long userId, String typeName);
}
