package com.example.blog_new.config.mybatisplus;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器：
 * - INSERT 时填充 createTime 和 updateTime
 * - UPDATE 时填充 updateTime
 *
 * 只对 BaseMapper 内置方法生效（insert / insertBatch / updateById ...），
 * 自定义 XML SQL 里的字段不受影响（比如 PostMapper.update 的 update_time = now() 仍然有效）。
 */
@Component
public class AutoFillMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        // createTime：只在字段为 null 时填充（避免业务手动覆盖）
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
        // updateTime：插入时也填一次
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
