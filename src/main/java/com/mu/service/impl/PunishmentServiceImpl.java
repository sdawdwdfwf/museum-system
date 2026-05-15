package com.mu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.PunishmentTypeMapper;
import com.mu.mapper.UserPunishmentMapper;
import com.mu.pojo.dto.CreatePunishmentTypeReq;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.dto.PunishReq;
import com.mu.pojo.entity.PunishmentType;
import com.mu.pojo.entity.UserPunishment;
import com.mu.service.PunishmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

import static com.mu.pojo.entity.table.UserPunishmentTableDef.USER_PUNISHMENT;

@Service
@RequiredArgsConstructor
public class PunishmentServiceImpl extends ServiceImpl<UserPunishmentMapper, UserPunishment> implements PunishmentService {

    private final PunishmentTypeMapper punishmentTypeMapper;

    @Override
    public List<PunishmentType> listTypes() {
        return punishmentTypeMapper.selectAll();
    }

    @Override
    public void createType(CreatePunishmentTypeReq req) {
        PunishmentType type = new PunishmentType()
                .setTypeCode(req.getTypeCode())
                .setTypeName(req.getTypeName())
                .setDescription(req.getDescription())
                .setStatus(PunishmentType.ENABLE);
        punishmentTypeMapper.insert(type);
    }

    @Override
    public void deleteType(Integer id) {
        punishmentTypeMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void punish(PunishReq req) {
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = null;
        if (req.getDuration() != -1) {
            endTime = startTime.plusSeconds(req.getDuration());
        }
        UserPunishment punishment = new UserPunishment()
                .setUserId(req.getUserId())
                .setPunishmentTypeId(req.getPunishmentTypeId())
                .setReason(req.getReason())
                .setOperatorId(StpUtil.getLoginIdAsLong())
                .setStartTime(startTime)
                .setEndTime(endTime)
                .setStatus(UserPunishment.ACTIVE);
        this.save(punishment);
    }

    @Override
    public PageResult<UserPunishment> listPunishments(PageQuery req) {
        Page<UserPunishment> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<UserPunishment> result = this.page(page, QueryWrapper.create());
        return new PageResult<>(result.getRecords(), result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }

    @Override
    public void revoke(Long id) {
        this.updateById(new UserPunishment().setId(id).setStatus(UserPunishment.REVOKED));
    }

    @Override
    public boolean isPunished(Long userId, String typeName) {
        PunishmentType type = punishmentTypeMapper.selectOneByQuery(QueryWrapper.create()
                .eq(PunishmentType::getTypeCode, typeName));
        if (type == null) {
            return false;
        }
        QueryWrapper queryWrapper = QueryWrapper.create()
                .where(USER_PUNISHMENT.USER_ID.eq(userId))
                .and(USER_PUNISHMENT.PUNISHMENT_TYPE_ID.eq(type.getId()))
                .and(USER_PUNISHMENT.STATUS.eq(UserPunishment.ACTIVE))
                .and((Consumer<QueryWrapper>) (QueryWrapper q) -> q.where(USER_PUNISHMENT.END_TIME.isNull())
                        .or(USER_PUNISHMENT.END_TIME.gt(LocalDateTime.now())));

        long count = mapper.selectCountByQuery(queryWrapper);

        return count > 0;
    }
}
