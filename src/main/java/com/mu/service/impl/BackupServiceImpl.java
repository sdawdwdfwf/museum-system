package com.mu.service.impl;

import com.mu.mapper.BackupRecordMapper;
import com.mu.service.BackupService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mu.pojo.dto.PageQuery;
import com.mu.pojo.dto.PageResult;
import com.mu.pojo.entity.BackupRecord;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackupServiceImpl extends ServiceImpl<BackupRecordMapper, BackupRecord> implements BackupService {

    // 注入 MyBatis-Flex 的 Mapper
    private final BackupRecordMapper backupRecordMapper;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${app.backup.mysql-container-name}")
    private String mysqlContainerName;

    @Value("${app.backup.db-name}")
    private String dbName;

    /**
     * 触发手动备份
     */
    public BackupRecord backup() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = dbName + "_" + timestamp + ".sql";

        File backupDir = new File("./backups");
        if (!backupDir.exists()) {
            boolean isSuccess = backupDir.mkdirs();
            if(!isSuccess){
                throw new RuntimeException("创建备份文件失败");
            }
        }
        File backupFile = new File(backupDir, fileName);

        // 1. 创建初始记录入库
        BackupRecord record = new BackupRecord();
        record.setFilePath(backupFile.getAbsolutePath());
        record.setStatus(BackupRecord.PROCESS);
        backupRecordMapper.insert(record); // MyBatis-Flex 内置基础 CRUD

        // 2. 异步执行备份
        asyncExecuteBackup(backupFile, record.getId());

        return record;
    }

    /**
     * 异步执行备份任务
     */
    @Async
    public void asyncExecuteBackup(File localBackupFile, Long recordId) {
        // 容器内的临时保存路径
        String containerTmpPath = "/tmp/" + localBackupFile.getName();
        List<String> command = new ArrayList<>();

        // 构建 docker exec 命令
        command.add("docker");
        command.add("exec");
        command.add(mysqlContainerName);
        command.add("mysqldump");
        command.add("-u" + username);
        command.add("-p" + password);
        command.add("--single-transaction"); // InnoDB 热备份必备
        command.add(dbName);
        command.add("-r");                  // 使用 -r 原子写入，防止生成空文件
        command.add(containerTmpPath);
        log.info("开始执行备份任务");
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // 实时消费输出流，防止大库导出时缓冲区溢出导致进程挂起
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("mysqldump output: {}", line);
                }
            }

            int exitCode = process.waitFor();
            BackupRecord updateRecord = new BackupRecord();
            updateRecord.setId(recordId);

            if (exitCode == 0) {
                // 【关键步骤】mysqldump 成功后，使用 docker cp 将文件从容器内拉到宿主机
                ProcessBuilder cpPb = new ProcessBuilder("docker", "cp",
                        mysqlContainerName + ":" + containerTmpPath,
                        localBackupFile.getAbsolutePath());
                cpPb.start().waitFor();

                updateRecord.setStatus(BackupRecord.SUCCESS);
                updateRecord.setFileSize(cn.hutool.core.io.FileUtil.size(localBackupFile));
                log.info("数据库备份成功: {}", localBackupFile.getAbsolutePath());

                // 清理7天前的旧备份
                cleanOldBackups(localBackupFile.getParentFile(), 7);
            } else {
                updateRecord.setStatus(BackupRecord.FAILURE);
                log.error("数据库备份失败，退出码: {}", exitCode);
            }
            backupRecordMapper.update(updateRecord);

        } catch (Exception e) {
            log.error("执行数据库备份时发生异常", e);
            BackupRecord updateRecord = new BackupRecord();
            updateRecord.setId(recordId);
            updateRecord.setStatus(BackupRecord.FAILURE);
            backupRecordMapper.update(updateRecord);
        }
    }

    /**
     * 分页查询备份记录（使用 MyBatis-Flex 的分页机制）
     */
    public PageResult<BackupRecord> page(PageQuery req) {
        // 构建 MyBatis-Flex 的分页对象
        Page<BackupRecord> flexPage = Page.of(req.getPageNum(), req.getPageSize());

        // 构建查询条件（这里以按时间倒序为例）
        QueryWrapper queryWrapper = QueryWrapper.create()
                .orderBy(BackupRecord::getBackupTime, false);

        // 执行分页查询
        backupRecordMapper.paginate(flexPage, queryWrapper);

        return new PageResult<>(flexPage.getRecords(), flexPage.getTotalRow(), req.getPageNum(), req.getPageSize());
    }

    /**
     * 获取备份文件实体
     */
    public File getFile(Long id) {
        BackupRecord record = backupRecordMapper.selectOneById(id);
        if (record == null || !BackupRecord.SUCCESS.equals(record.getStatus())) {
            throw new RuntimeException("备份文件不存在或尚未生成完毕");
        }
        File file = new File(record.getFilePath());
        if (!file.exists()) {
            throw new RuntimeException("备份文件已被物理删除");
        }
        return file;
    }

    private void cleanOldBackups(File dir, int daysToKeep) {
        long threshold = System.currentTimeMillis() - ((long) daysToKeep * 24 * 60 * 60 * 1000);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".sql"));
        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < threshold) {
                    boolean deleted = file.delete();
                    log.info("清理过期备份文件: {}, 结果: {}", file.getName(), deleted);
                }
            }
        }
    }
}