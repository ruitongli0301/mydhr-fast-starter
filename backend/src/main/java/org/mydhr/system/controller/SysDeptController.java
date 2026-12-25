package org.mydhr.system.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.mydhr.common.core.domain.R;
import org.mydhr.common.satoken.LoginHelper;
import org.mydhr.common.satoken.LoginUser;
import org.mydhr.system.domain.EmpAssignment;
import org.mydhr.system.domain.OrgPerson;
import org.mydhr.system.domain.OrgPosition;
import org.mydhr.system.domain.SysDept;
import org.mydhr.system.mapper.EmpAssignmentMapper;
import org.mydhr.system.mapper.OrgPersonMapper;
import org.mydhr.system.mapper.OrgPositionMapper;
import org.mydhr.system.mapper.SysDeptMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class SysDeptController {

    private final SysDeptMapper deptMapper;
    private final OrgPersonMapper personMapper;
    private final OrgPositionMapper positionMapper;
    private final EmpAssignmentMapper assignmentMapper;

    /** 获取当前用户数据权限范围内的组织列表 */
    @GetMapping("/dept/list")
    public R<List<SysDept>> deptList() {
        LoginUser user = LoginHelper.getLoginUser();
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && scope.isEmpty()) {
            return R.ok(Collections.emptyList());
        }
        LambdaQueryWrapper<SysDept> qw = new LambdaQueryWrapper<SysDept>()
            .eq(SysDept::getTenantId, user.getTenantId())
            .eq(SysDept::getStatus, "0")
            .orderByAsc(SysDept::getOrderNum);
        if (scope != null) {
            qw.in(SysDept::getDeptId, scope);
        }
        return R.ok(deptMapper.selectList(qw));
    }

    /** 获取当前用户数据权限范围内的员工下拉列表（严禁跨组织泄露） */
    @GetMapping("/person/list")
    public R<List<OrgPerson>> personList() {
        LoginUser user = LoginHelper.getLoginUser();
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && scope.isEmpty()) {
            return R.ok(Collections.emptyList());
        }
        LambdaQueryWrapper<OrgPerson> qw = new LambdaQueryWrapper<OrgPerson>()
            .eq(OrgPerson::getTenantId, user.getTenantId())
            .eq(OrgPerson::getStatus, "0")
            .orderByAsc(OrgPerson::getEmpNo);
        if (scope != null) {
            qw.in(OrgPerson::getDeptId, scope);
        }
        return R.ok(personMapper.selectList(qw));
    }

    /** 获取当前用户数据权限范围内的职位列表 */
    @GetMapping("/position/list")
    public R<List<OrgPosition>> positionList(@RequestParam(required = false) Long deptId) {
        LoginUser user = LoginHelper.getLoginUser();
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && scope.isEmpty()) {
            return R.ok(Collections.emptyList());
        }
        if (scope != null && deptId != null && !scope.contains(deptId)) {
            return R.ok(Collections.emptyList());
        }
        LambdaQueryWrapper<OrgPosition> qw = new LambdaQueryWrapper<OrgPosition>()
            .eq(OrgPosition::getTenantId, user.getTenantId())
            .eq(OrgPosition::getStatus, "0")
            .orderByAsc(OrgPosition::getPositionId);
        if (scope != null) {
            qw.in(OrgPosition::getDeptId, scope);
        }
        if (deptId != null) {
            qw.eq(OrgPosition::getDeptId, deptId);
        }
        return R.ok(positionMapper.selectList(qw));
    }

    /** 获取当前用户数据权限范围内的有效任职关系（按任职机构隔离，支持业务日 asOf 过滤） */
    @GetMapping("/assignment/list")
    public R<List<EmpAssignment>> assignmentList(@RequestParam(required = false) String asOf) {
        LoginUser user = LoginHelper.getLoginUser();
        Set<Long> scope = user.getAuthorizedDeptIds();
        if (scope != null && scope.isEmpty()) {
            return R.ok(Collections.emptyList());
        }
        LambdaQueryWrapper<EmpAssignment> qw = new LambdaQueryWrapper<EmpAssignment>()
            .eq(EmpAssignment::getTenantId, user.getTenantId())
            .eq(EmpAssignment::getStatus, "0")
            .orderByAsc(EmpAssignment::getAssignmentId);
        if (scope != null) {
            qw.in(EmpAssignment::getDeptId, scope);
        }
        if (StrUtil.isNotBlank(asOf)) {
            qw.le(EmpAssignment::getStartDate, asOf)
              .and(w -> w.isNull(EmpAssignment::getEndDate).or().gt(EmpAssignment::getEndDate, asOf));
        }
        return R.ok(assignmentMapper.selectList(qw));
    }
}
