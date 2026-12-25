package org.mydhr.common.mybatis;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.mydhr.common.satoken.LoginHelper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Date;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.SQLITE));
        return interceptor;
    }

    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                Date now = new Date();
                Long userId = 1L;
                Long deptId = 100L;
                String tenantId = "000000";
                try {
                    userId = LoginHelper.getUserId();
                    deptId = LoginHelper.getDeptId();
                    tenantId = LoginHelper.getTenantId();
                } catch (Exception ignored) {
                }
                this.strictInsertFill(metaObject, "tenantId", String.class, tenantId);
                this.strictInsertFill(metaObject, "createDept", Long.class, deptId);
                this.strictInsertFill(metaObject, "createBy", Long.class, userId);
                this.strictInsertFill(metaObject, "createTime", Date.class, now);
                this.strictInsertFill(metaObject, "updateBy", Long.class, userId);
                this.strictInsertFill(metaObject, "updateTime", Date.class, now);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                Long userId = 1L;
                try {
                    userId = LoginHelper.getUserId();
                } catch (Exception ignored) {
                }
                this.strictUpdateFill(metaObject, "updateBy", Long.class, userId);
                this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
            }
        };
    }
}
