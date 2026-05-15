package com.mu.service.impl;

import cn.hutool.core.io.IoUtil;
import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.mu.mapper.SensitiveWordMapper;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.SensitiveWord;
import com.mu.service.SensitiveWordService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {

    @Override
    public void addBatch(List<String> words, String category) {
        List<SensitiveWord> list = words.stream()
                .map(word -> new SensitiveWord().setWord(word).setCategory(category))
                .toList();
        this.saveBatch(list);
    }

    @Override
    public PageResult<SensitiveWord> page(PageQuery req) {
        Page<SensitiveWord> page = new Page<>(req.getPageNum(), req.getPageSize());
        Page<SensitiveWord> result = this.page(page, QueryWrapper.create());
        return new PageResult<>(result.getRecords(), result.getTotalRow(),
                req.getPageNum(), req.getPageSize());
    }

    @Override
    public void importFromFile(MultipartFile file, String category) {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new RuntimeException("文件名不能为空");
        }
        String ext = filename.substring(filename.lastIndexOf('.')).toLowerCase();
        List<String> words = switch (ext) {
            case ".txt" -> parseTxt(file);
            case ".csv" -> parseCsv(file);
            case ".xlsx", ".xls" -> parseExcel(file);
            default -> throw new RuntimeException("不支持的文件格式");
        };
        if (!words.isEmpty()) {
            this.addBatch(words, category);
        }
    }

    private List<String> parseTxt(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return IoUtil.readLines(in, StandardCharsets.UTF_8, new ArrayList<>());
        } catch (Exception e) {
            throw new RuntimeException("解析txt文件失败");
        }
    }

    private List<String> parseCsv(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            List<String> lines = IoUtil.readLines(in, StandardCharsets.UTF_8, new ArrayList<>());
            return lines.stream()
                    .map(line -> line.split(",")[0].trim())
                    .filter(word -> !word.isEmpty())
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("解析csv文件失败");
        }
    }

    private List<String> parseExcel(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            ExcelReader reader = ExcelUtil.getReader(in);
            List<String> words = new ArrayList<>();
            for (int i = 0; i < reader.getRowCount(); i++) {
                String word = reader.readCellValue(0, i).toString().trim();
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
            reader.close();
            return words;
        } catch (Exception e) {
            throw new RuntimeException("解析excel文件失败");
        }
    }
}
