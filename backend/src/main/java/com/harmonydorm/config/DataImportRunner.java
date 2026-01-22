package com.harmonydorm.config;

import com.harmonydorm.util.DataImporter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * 应用启动后执行数据导入
 * 使用 --spring.profiles.active=import-data 启用时执行
 */
@Component
@Profile("import-data")
public class DataImportRunner implements CommandLineRunner {

    private final DataImporter dataImporter;

    public DataImportRunner(DataImporter dataImporter) {
        this.dataImporter = dataImporter;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始导入数据...");
        dataImporter.importData();
        System.out.println("数据导入完成，应用将退出...");
        System.exit(0);
    }
}
