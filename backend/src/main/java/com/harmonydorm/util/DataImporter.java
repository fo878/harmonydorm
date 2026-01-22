package com.harmonydorm.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * 临时数据导入工具
 * 用于导入学生和宿舍数据
 */
@Component
public class DataImporter {

    private final JdbcTemplate jdbcTemplate;

    public DataImporter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void importData() {
        try {
            // 读取 SQL 文件
            String sqlFile = "/data/harmonydorm/database/migrations/002_import_students.sql";
            List<String> lines = Files.readAllLines(Paths.get(sqlFile));

            StringBuilder sql = new StringBuilder();
            for (String line : lines) {
                // 跳过注释
                if (line.trim().startsWith("--")) {
                    continue;
                }
                // 跳过空行
                if (line.trim().isEmpty()) {
                    continue;
                }
                sql.append(line).append("\n");

                // 如果行以分号结尾，执行 SQL
                if (line.trim().endsWith(";")) {
                    try {
                        jdbcTemplate.execute(sql.toString());
                        System.out.println("执行成功: " + sql.toString().substring(0, Math.min(100, sql.length())));
                    } catch (Exception e) {
                        System.err.println("执行失败: " + e.getMessage());
                        System.err.println("SQL: " + sql.toString());
                    }
                    sql = new StringBuilder();
                }
            }

            System.out.println("数据导入完成！");

            // 验证导入结果
            Integer dormCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM dormitory", Integer.class);
            Integer studentCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM student", Integer.class);

            System.out.println("导入统计:");
            System.out.println("宿舍数量: " + dormCount);
            System.out.println("学生数量: " + studentCount);

        } catch (Exception e) {
            System.err.println("导入失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
