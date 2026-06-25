package com.example.aiqa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aiqa.dto.DocumentSaveRequest;
import com.example.aiqa.entity.KnowledgeDocument;
import com.example.aiqa.mapper.DocumentMapper;
import com.example.aiqa.vo.DocumentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DocumentService {

    private final DocumentMapper documentMapper;
    private final UserService userService;

    public DocumentService(DocumentMapper documentMapper, UserService userService) {
        this.documentMapper = documentMapper;
        this.userService = userService;
    }

    public Long create(DocumentSaveRequest request) {
        userService.requireUser(request.getUserId());
        KnowledgeDocument document = new KnowledgeDocument();
        BeanUtils.copyProperties(request, document);
        documentMapper.insert(document);
        return document.getId();
    }

    public List<DocumentVO> list(Long userId) {
        userService.requireUser(userId);
        return documentMapper.selectList(new LambdaQueryWrapper<KnowledgeDocument>()
                        .eq(KnowledgeDocument::getUserId, userId)
                        .orderByDesc(KnowledgeDocument::getCreateTime))
                .stream()
                .map(this::toVO)
                .toList();
    }

    public List<DocumentVO> search(Long userId, String keyword) {
        userService.requireUser(userId);
        boolean hasKeyword = StringUtils.hasText(keyword);
        return documentMapper.selectList(new LambdaQueryWrapper<KnowledgeDocument>()
                        .eq(KnowledgeDocument::getUserId, userId)
                        .and(hasKeyword, wrapper -> wrapper
                                .like(KnowledgeDocument::getTitle, keyword)
                                .or()
                                .like(KnowledgeDocument::getContent, keyword)
                                .or()
                                .like(KnowledgeDocument::getTags, keyword))
                        .orderByDesc(KnowledgeDocument::getCreateTime)
                        .last("LIMIT 5"))
                .stream()
                .map(this::toVO)
                .toList();
    }

    private DocumentVO toVO(KnowledgeDocument document) {
        DocumentVO vo = new DocumentVO();
        BeanUtils.copyProperties(document, vo);
        return vo;
    }
}
