package com.example.aiqa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aiqa.dto.InternalQaSaveRequest;
import com.example.aiqa.entity.QaRecord;
import com.example.aiqa.mapper.QaRecordMapper;
import com.example.aiqa.vo.QaRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QaRecordService {

    private final QaRecordMapper qaRecordMapper;
    private final UserService userService;

    public QaRecordService(QaRecordMapper qaRecordMapper, UserService userService) {
        this.qaRecordMapper = qaRecordMapper;
        this.userService = userService;
    }

    public Long save(InternalQaSaveRequest request) {
        userService.requireUser(request.getUserId());
        QaRecord record = new QaRecord();
        BeanUtils.copyProperties(request, record);
        qaRecordMapper.insert(record);
        return record.getId();
    }

    public List<QaRecordVO> history(Long userId) {
        userService.requireUser(userId);
        return qaRecordMapper.selectList(new LambdaQueryWrapper<QaRecord>()
                        .eq(QaRecord::getUserId, userId)
                        .orderByDesc(QaRecord::getCreateTime)
                        .last("LIMIT 20"))
                .stream()
                .map(this::toVO)
                .toList();
    }

    private QaRecordVO toVO(QaRecord record) {
        QaRecordVO vo = new QaRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
