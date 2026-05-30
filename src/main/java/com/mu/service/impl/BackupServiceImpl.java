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

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackupServiceImpl extends ServiceImpl<BackupRecordMapper, BackupRecord> implements BackupService {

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
            if (!isSuccess) {
                throw new RuntimeException("创建备份文件失败");
            }
        }
        File backupFile = new File(backupDir, fileName);

        // 1. 创建初始记录入库
        BackupRecord record = new BackupRecord();
        record.setFilePath(backupFile.getAbsolutePath());
        record.setStatus(BackupRecord.PROCESS);
        backupRecordMapper.insert(record);

        // 2. 异步执行备份
        asyncExecuteBackup(backupFile, record.getId());

        return record;
    }

    /**
     * 异步执行备份任务
     */
    @Async
    public void asyncExecuteBackup(File localBackupFile, Long recordId) {
        String containerTmpPath = "/tmp/" + localBackupFile.getName();
        List<String> command = new ArrayList<>();

        command.add("docker");
        command.add("exec");
        command.add(mysqlContainerName);
        command.add("mysqldump");
        command.add("-u" + username);
        command.add("-p" + password);
        command.add("--single-transaction");
        command.add(dbName);
        command.add("-r");
        command.add(containerTmpPath);

        log.info("开始执行备份任务");
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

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
     * 分页查询备份记录
     */
    public PageResult<BackupRecord> page(PageQuery req) {
        Page<BackupRecord> flexPage = Page.of(req.getPageNum(), req.getPageSize());
        QueryWrapper queryWrapper = QueryWrapper.create()
                .orderBy(BackupRecord::getBackupTime, false);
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

    /**
     * 数据库恢复逻辑
     * 1. 重建数据库 (DROP & CREATE)
     * 2. 执行 db_init.sql (确保表结构存在)
     * 3. 导入业务数据
     */
    @Override
    public void restore(Long id) {
        BackupRecord record = backupRecordMapper.selectOneById(id);
        if (record == null || !BackupRecord.SUCCESS.equals(record.getStatus())) {
            throw new RuntimeException("备份文件不存在或尚未生成完毕");
        }
        File file = new File(record.getFilePath());
        if (!file.exists()) {
            throw new RuntimeException("备份文件不存在");
        }

        try {
            // Step 1: 先重建数据库 (DROP & CREATE)
            // 这一步可以彻底解决 GTID 冲突问题
            log.info("正在重建数据库: {} ...", dbName);
            ProcessBuilder pbInit = new ProcessBuilder(
                    "docker", "exec", mysqlContainerName,
                    "mysql", "-u" + username, "-p" + password,
                    "-e", "DROP DATABASE IF EXISTS " + dbName + "; CREATE DATABASE " + dbName + " DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
            );
            Process processInit = pbInit.start();
            int exitCodeInit = processInit.waitFor();
            if (exitCodeInit != 0) {
                throw new RuntimeException("数据库重建失败 (DROP/CREATE DATABASE)，退出码: " + exitCodeInit);
            }

            // Step 2: 执行初始化 SQL 脚本 (db_init.sql)
            // 假设 db_init.sql 在项目根目录下
            File initSqlFile = new File("db_init.sql");
            if (!initSqlFile.exists()) {
                log.warn("未找到 db_init.sql，跳过初始化表结构步骤。请确保该文件存在以避免日志表报错。");
            } else {
                log.info("正在执行初始化脚本: db_init.sql ...");
                ProcessBuilder pbInitDb = new ProcessBuilder(
                        "docker", "exec", "-i",
                        mysqlContainerName,
                        "mysql", "-u" + username, "-p" + password,
                        dbName
                );
                pbInitDb.redirectErrorStream(true);
                Process processInitDb = pbInitDb.start();

                // 写入 SQL 文件内容
                try (FileInputStream fis = new FileInputStream(initSqlFile);
                     OutputStream os = processInitDb.getOutputStream()) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = fis.read(buffer)) != -1) {
                        os.write(buffer, 0, len);
                    }
                    os.flush();
                }

                // 检查执行结果
                int exitCodeInitDb = processInitDb.waitFor();
                if (exitCodeInitDb != 0) {
                    // 读取错误信息
                    StringBuilder errorOutput = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(processInitDb.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            errorOutput.append(line).append("\n");
                        }
                    }
                    throw new RuntimeException("初始化数据库表结构失败，退出码: " + exitCodeInitDb + ", 错误信息: " + errorOutput);
                }
            }

            // Step 3: 导入业务数据 (备份文件)
            log.info("正在导入业务数据: {} ...", file.getName());

            // 1. 准备临时的 SQL 脚本内容
            // 思路：先关闭二进制日志，再导入数据，防止 GTID 冲突
            StringBuilder sqlCommands = new StringBuilder();

            // 关键修复：在当前会话中禁用二进制日志记录
            // 这样做可以绕过 GTID 检查，允许我们导入数据
            sqlCommands.append("SET sql_log_bin = 0;\n");

            // 2. 读取备份文件内容并追加到命令中
            try {
                String fileContent = Files.readString(file.toPath());
                sqlCommands.append(fileContent);
            } catch (IOException e) {
                log.error("读取备份文件失败", e);
                throw new RuntimeException("读取备份文件失败: " + e.getMessage());
            }

            // ==========================================================
            // Step 3: 导入业务数据 (备份文件) - 终极修复版
            // ==========================================================
            log.info("正在导入业务数据: {} ...", file.getName());

            ProcessBuilder pbImport = new ProcessBuilder(
                    "docker", "exec", "-i",
                    mysqlContainerName,
                    "mysql",
                    "-u" + username,
                    "-p" + password,
                    "--default-character-set=utf8mb4",
                    dbName
            );

            // 关键：合并标准输出和错误输出，确保能抓到所有 MySQL 报错
            pbImport.redirectErrorStream(true);
            Process processImport = pbImport.start();

            // 将构建好的 SQL 命令写入 MySQL 进程
            try (OutputStream os = processImport.getOutputStream();
                 PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, java.nio.charset.StandardCharsets.UTF_8))) {

                // 【核心防御机制】：强制关闭二进制日志记录，绕过 GTID 检查
                // 注意：如果用户权限不足，这里会报错并被下面的逻辑捕获
                writer.println("SET sql_log_bin = 0;");

                // 读取备份文件内容并写入
                String fileContent = Files.readString(file.toPath());

                // 【安全过滤】：如果备份文件中包含 GTID_PURGED 语句，直接将其注释掉，防止双重保险失效
                fileContent = fileContent.replaceAll("(?m)^SET @@GLOBAL\\.GTID_PURGED\\s*=.*;", "-- [System Filtered] SET @@GLOBAL.GTID_PURGED removed to prevent conflicts");

                writer.print(fileContent);
                writer.flush();
                // 必须关闭流，通知 MySQL 输入结束
            } catch (IOException e) {
                log.error("向 MySQL 进程写入 SQL 数据时发生 IO 异常", e);
                throw new RuntimeException("写入 SQL 数据失败: " + e.getMessage());
            }

            // 异步且完整地消费输出流，防止缓冲区阻塞导致进程假死
            StringBuilder outputLog = new StringBuilder();
            StreamGobbler outputGobbler = new StreamGobbler(processImport.getInputStream(), line -> {
                outputLog.append(line).append("\n");
                log.debug("MySQL Import Output: {}", line);
            });
            outputGobbler.start();

            int exitCode = processImport.waitFor();
            outputGobbler.join(); // 等待日志读取完毕

            // 【致命一击】：如果导入失败，将完整的 MySQL 输出日志附加到异常信息中！
            if (exitCode != 0) {
                log.error("数据库导入失败，退出码: {}\n详细日志:\n{}", exitCode, outputLog);
                throw new RuntimeException("数据库导入失败，退出码: " + exitCode + "\nMySQL 详细报错:\n" + outputLog);
            }

            log.info("数据库恢复成功, 备份文件: {}", file.getAbsolutePath());

            // 4. 将构建好的 SQL 命令写入 MySQL 进程
            try (OutputStream os = processImport.getOutputStream();
                 PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, java.nio.charset.StandardCharsets.UTF_8))) {

                // 写入所有 SQL 命令
                writer.print(sqlCommands);
                writer.flush();
                // 关闭流，通知 MySQL 输入结束
            }

            // 5. 读取执行结果（成功或失败信息）
            // 使用线程安全的方式读取输出流，防止缓冲区阻塞
            outputGobbler = new StreamGobbler(processImport.getInputStream(), log::info);
            StreamGobbler errorGobbler = new StreamGobbler(processImport.getErrorStream(), log::error);

            outputGobbler.start();
            errorGobbler.start();

            // 6. 等待进程结束
            exitCode = processImport.waitFor();
            outputGobbler.join();
            errorGobbler.join();

            if (exitCode != 0) {
                throw new RuntimeException("数据库导入失败，退出码: " + exitCode);
            }

            log.info("数据库导入成功");

            // 读取并打印 MySQL 的输出（用于排查具体错误）
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(processImport.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    log.debug("MySQL Import: {}", line);
                }
            }

            int exitCodeImport = processImport.waitFor();
            if (exitCodeImport != 0) {
                throw new RuntimeException("数据库导入失败，退出码: " + exitCodeImport + ", 详情: " + output);
            }

            log.info("数据库恢复成功, 备份文件: {}", file.getAbsolutePath());

        } catch (Exception e) {
            log.error("数据库恢复失败", e);
            throw new RuntimeException("数据库恢复失败: " + e.getMessage());
        }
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

    // 辅助类：用于异步读取进程输出流，防止阻塞
    static class StreamGobbler extends Thread {
        private InputStream inputStream;
        private Consumer<String> consumer;

        public StreamGobbler(InputStream inputStream, Consumer<String> consumer) {
            this.inputStream = inputStream;
            this.consumer = consumer;
        }

        @Override
        public void run() {
            new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8)).lines().forEach(consumer);
        }
    }
}